package com.zqgym.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zqgym.common.exception.BusinessException;
import com.zqgym.dao.mapper.MembershipCardMapper;
import com.zqgym.entity.MembershipCard;
import com.zqgym.entity.enums.CardStatus;
import com.zqgym.entity.enums.CardType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("会员卡服务测试")
class MembershipCardServiceTest {

    @Mock
    private MembershipCardMapper membershipCardMapper;

    @InjectMocks
    private com.zqgym.service.impl.MembershipCardServiceImpl membershipCardService;

    private MembershipCard testCard;

    @BeforeEach
    void setUp() {
        testCard = new MembershipCard();
        testCard.setId(1L);
        testCard.setMemberId(1L);
        testCard.setCardNo("GYM20260504001");
        testCard.setCardType(CardType.TIME_LIMITED);
        testCard.setStatus(CardStatus.ACTIVE);
        testCard.setStartDate(LocalDate.now());
        testCard.setEndDate(LocalDate.now().plusDays(30));
        testCard.setFreezeDays(0);
    }

    @Test
    @DisplayName("测试获取激活的会员卡")
    void testGetActiveCardByMemberId() {
        when(membershipCardMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(testCard);

        MembershipCard card = membershipCardService.getActiveCardByMemberId(1L);

        assertNotNull(card);
        assertEquals(1L, card.getMemberId());
        assertEquals(CardStatus.ACTIVE, card.getStatus());
    }

    @Test
    @DisplayName("测试创建会员卡成功")
    void testCreateCard_Success() {
        MembershipCard newCard = new MembershipCard();
        newCard.setMemberId(2L);
        newCard.setCardType(CardType.SESSION_LIMITED);
        newCard.setTotalSessions(20);
        newCard.setStartDate(LocalDate.now());
        newCard.setEndDate(LocalDate.now().plusDays(365));

        when(membershipCardMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);
        when(membershipCardMapper.insert(any(MembershipCard.class))).thenReturn(1);

        MembershipCard created = membershipCardService.createCard(newCard);

        assertNotNull(created);
        assertNotNull(created.getCardNo());
        assertEquals(CardStatus.ACTIVE, created.getStatus());
        assertEquals(0, created.getUsedSessions());
        verify(membershipCardMapper, times(1)).insert(any(MembershipCard.class));
    }

    @Test
    @DisplayName("测试创建会员卡 - 已有激活卡")
    void testCreateCard_AlreadyActive() {
        MembershipCard newCard = new MembershipCard();
        newCard.setMemberId(1L);

        when(membershipCardMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(testCard);

        BusinessException exception = assertThrows(BusinessException.class, 
            () -> membershipCardService.createCard(newCard));
        
        assertEquals("已有激活的会员卡", exception.getMessage());
    }

    @Test
    @DisplayName("测试冻结会员卡成功")
    void testFreezeCard_Success() {
        when(membershipCardMapper.selectById(anyLong())).thenReturn(testCard);
        when(membershipCardMapper.updateById(any(MembershipCard.class))).thenReturn(1);

        assertDoesNotThrow(() -> membershipCardService.freezeCard(1L, 7));

        assertEquals(CardStatus.FROZEN, testCard.getStatus());
        assertEquals(7, testCard.getFreezeDays());
        assertNotNull(testCard.getFreezeStartDate());
    }

    @Test
    @DisplayName("测试冻结会员卡 - 已冻结")
    void testFreezeCard_AlreadyFrozen() {
        testCard.setStatus(CardStatus.FROZEN);
        when(membershipCardMapper.selectById(anyLong())).thenReturn(testCard);

        BusinessException exception = assertThrows(BusinessException.class, 
            () -> membershipCardService.freezeCard(1L, 7));
        
        assertEquals("会员卡已冻结", exception.getMessage());
    }

    @Test
    @DisplayName("测试解冻会员卡 - 有效期顺延")
    void testUnfreezeCard_ExtendExpiration() {
        testCard.setStatus(CardStatus.FROZEN);
        testCard.setFreezeDays(7);
        testCard.setFreezeStartDate(LocalDate.now().minusDays(3));
        LocalDate originalEndDate = testCard.getEndDate();

        when(membershipCardMapper.selectById(anyLong())).thenReturn(testCard);
        when(membershipCardMapper.updateById(any(MembershipCard.class))).thenReturn(1);

        assertDoesNotThrow(() -> membershipCardService.unfreezeCard(1L));

        assertEquals(CardStatus.ACTIVE, testCard.getStatus());
        assertEquals(0, testCard.getFreezeDays());
        assertNull(testCard.getFreezeStartDate());
        assertEquals(originalEndDate.plusDays(7), testCard.getEndDate());
    }

    @Test
    @DisplayName("测试解冻会员卡 - 不是冻结状态")
    void testUnfreezeCard_NotFrozen() {
        when(membershipCardMapper.selectById(anyLong())).thenReturn(testCard);

        BusinessException exception = assertThrows(BusinessException.class, 
            () -> membershipCardService.unfreezeCard(1L));
        
        assertEquals("会员卡不是冻结状态", exception.getMessage());
    }

    @Test
    @DisplayName("测试检查会员卡是否可用 - 限时卡有效")
    void testCanUseCard_TimeLimitedValid() {
        testCard.setCardType(CardType.TIME_LIMITED);
        testCard.setStatus(CardStatus.ACTIVE);
        testCard.setEndDate(LocalDate.now().plusDays(30));

        when(membershipCardMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(testCard);

        boolean canUse = membershipCardService.canUseCard(1L);

        assertTrue(canUse);
    }

    @Test
    @DisplayName("测试检查会员卡是否可用 - 限时卡已过期")
    void testCanUseCard_TimeLimitedExpired() {
        testCard.setCardType(CardType.TIME_LIMITED);
        testCard.setStatus(CardStatus.ACTIVE);
        testCard.setEndDate(LocalDate.now().minusDays(1));

        when(membershipCardMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(testCard);

        boolean canUse = membershipCardService.canUseCard(1L);

        assertFalse(canUse);
    }

    @Test
    @DisplayName("测试检查会员卡是否可用 - 次卡有剩余次数")
    void testCanUseCard_SessionLimitedWithRemaining() {
        testCard.setCardType(CardType.SESSION_LIMITED);
        testCard.setTotalSessions(20);
        testCard.setUsedSessions(10);
        testCard.setStatus(CardStatus.ACTIVE);

        when(membershipCardMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(testCard);

        boolean canUse = membershipCardService.canUseCard(1L);

        assertTrue(canUse);
    }

    @Test
    @DisplayName("测试检查会员卡是否可用 - 次卡次数用完")
    void testCanUseCard_SessionLimitedNoRemaining() {
        testCard.setCardType(CardType.SESSION_LIMITED);
        testCard.setTotalSessions(20);
        testCard.setUsedSessions(20);
        testCard.setStatus(CardStatus.ACTIVE);

        when(membershipCardMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(testCard);

        boolean canUse = membershipCardService.canUseCard(1L);

        assertFalse(canUse);
    }

    @Test
    @DisplayName("测试检查会员卡是否可用 - 卡已冻结")
    void testCanUseCard_Frozen() {
        testCard.setStatus(CardStatus.FROZEN);

        when(membershipCardMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(testCard);

        boolean canUse = membershipCardService.canUseCard(1L);

        assertFalse(canUse);
    }

    @Test
    @DisplayName("测试检查会员卡是否可用 - 没有卡")
    void testCanUseCard_NoCard() {
        when(membershipCardMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);

        boolean canUse = membershipCardService.canUseCard(1L);

        assertFalse(canUse);
    }

    @Test
    @DisplayName("测试扣减次卡次数")
    void testDeductSession_Success() {
        testCard.setCardType(CardType.SESSION_LIMITED);
        testCard.setTotalSessions(20);
        testCard.setUsedSessions(10);

        when(membershipCardMapper.selectById(anyLong())).thenReturn(testCard);
        when(membershipCardMapper.updateById(any(MembershipCard.class))).thenReturn(1);

        assertDoesNotThrow(() -> membershipCardService.deductSession(1L));

        assertEquals(11, testCard.getUsedSessions());
    }

    @Test
    @DisplayName("测试扣减次卡次数 - 次数不足")
    void testDeductSession_Insufficient() {
        testCard.setCardType(CardType.SESSION_LIMITED);
        testCard.setTotalSessions(20);
        testCard.setUsedSessions(20);

        when(membershipCardMapper.selectById(anyLong())).thenReturn(testCard);

        BusinessException exception = assertThrows(BusinessException.class, 
            () -> membershipCardService.deductSession(1L));
        
        assertEquals("会员卡次数不足", exception.getMessage());
    }

    @Test
    @DisplayName("测试扣减次卡次数 - 非次卡不扣减")
    void testDeductSession_NotSessionLimited() {
        testCard.setCardType(CardType.TIME_LIMITED);

        when(membershipCardMapper.selectById(anyLong())).thenReturn(testCard);

        assertDoesNotThrow(() -> membershipCardService.deductSession(1L));

        verify(membershipCardMapper, never()).updateById(any(MembershipCard.class));
    }
}
