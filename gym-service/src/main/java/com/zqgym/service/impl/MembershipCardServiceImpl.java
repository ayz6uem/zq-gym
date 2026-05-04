package com.zqgym.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zqgym.common.exception.BusinessException;
import com.zqgym.dao.mapper.MembershipCardMapper;
import com.zqgym.entity.MembershipCard;
import com.zqgym.entity.enums.CardStatus;
import com.zqgym.entity.enums.CardType;
import com.zqgym.service.MembershipCardService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class MembershipCardServiceImpl extends ServiceImpl<MembershipCardMapper, MembershipCard> 
        implements MembershipCardService {

    @Override
    public MembershipCard getActiveCardByMemberId(Long memberId) {
        return getOne(new LambdaQueryWrapper<MembershipCard>()
                .eq(MembershipCard::getMemberId, memberId)
                .eq(MembershipCard::getStatus, CardStatus.ACTIVE)
                .last("LIMIT 1"));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MembershipCard createCard(MembershipCard card) {
        MembershipCard existingCard = getActiveCardByMemberId(card.getMemberId());
        if (existingCard != null) {
            throw new BusinessException("已有激活的会员卡");
        }

        card.setCardNo(generateCardNo());
        card.setStatus(CardStatus.ACTIVE);
        card.setUsedSessions(0);
        card.setFreezeDays(0);
        save(card);
        return card;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void freezeCard(Long cardId, Integer freezeDays) {
        MembershipCard card = getById(cardId);
        if (card == null) {
            throw new BusinessException("会员卡不存在");
        }
        if (card.getStatus() == CardStatus.FROZEN) {
            throw new BusinessException("会员卡已冻结");
        }
        if (card.getStatus() != CardStatus.ACTIVE) {
            throw new BusinessException("会员卡状态异常");
        }

        card.setStatus(CardStatus.FROZEN);
        card.setFreezeDays(freezeDays != null ? freezeDays : 0);
        card.setFreezeStartDate(LocalDate.now());
        updateById(card);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void unfreezeCard(Long cardId) {
        MembershipCard card = getById(cardId);
        if (card == null) {
            throw new BusinessException("会员卡不存在");
        }
        if (card.getStatus() != CardStatus.FROZEN) {
            throw new BusinessException("会员卡不是冻结状态");
        }

        int freezeDays = card.getFreezeDays() != null ? card.getFreezeDays() : 0;
        if (freezeDays > 0 && card.getEndDate() != null) {
            card.setEndDate(card.getEndDate().plusDays(freezeDays));
        }

        card.setStatus(CardStatus.ACTIVE);
        card.setFreezeDays(0);
        card.setFreezeStartDate(null);
        updateById(card);
    }

    @Override
    public boolean canUseCard(Long memberId) {
        MembershipCard card = getActiveCardByMemberId(memberId);
        if (card == null) {
            return false;
        }

        if (card.getStatus() != CardStatus.ACTIVE) {
            return false;
        }

        if (card.getCardType() == CardType.SESSION_LIMITED) {
            return card.getRemainingSessions() > 0;
        }

        if (card.getEndDate() != null) {
            return card.getEndDate().isAfter(LocalDate.now()) 
                    || card.getEndDate().isEqual(LocalDate.now());
        }

        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void extendCardExpiration(Long cardId, int extendedDays) {
        MembershipCard card = getById(cardId);
        if (card == null) {
            throw new BusinessException("会员卡不存在");
        }

        if (card.getEndDate() != null) {
            card.setEndDate(card.getEndDate().plusDays(extendedDays));
        } else {
            card.setEndDate(LocalDate.now().plusDays(extendedDays));
        }
        updateById(card);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deductSession(Long cardId) {
        MembershipCard card = getById(cardId);
        if (card == null) {
            throw new BusinessException("会员卡不存在");
        }

        if (card.getCardType() == CardType.SESSION_LIMITED) {
            int usedSessions = card.getUsedSessions() != null ? card.getUsedSessions() : 0;
            int totalSessions = card.getTotalSessions() != null ? card.getTotalSessions() : 0;

            if (usedSessions >= totalSessions) {
                throw new BusinessException("会员卡次数不足");
            }

            card.setUsedSessions(usedSessions + 1);
            updateById(card);
        }
    }

    private String generateCardNo() {
        return "GYM" + System.currentTimeMillis();
    }
}
