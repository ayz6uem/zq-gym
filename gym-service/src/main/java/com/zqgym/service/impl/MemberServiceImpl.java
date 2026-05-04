package com.zqgym.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zqgym.common.exception.BusinessException;
import com.zqgym.dao.mapper.MemberMapper;
import com.zqgym.entity.Member;
import com.zqgym.entity.enums.MemberStatus;
import com.zqgym.service.MemberService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class MemberServiceImpl extends ServiceImpl<MemberMapper, Member> implements MemberService {

    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Member register(Member member) {
        Member existingMember = getByPhone(member.getPhone());
        if (existingMember != null) {
            throw new BusinessException("手机号已被注册");
        }

        member.setPassword(passwordEncoder.encode(member.getPassword()));
        member.setStatus(MemberStatus.ACTIVE);
        member.setJoinDate(LocalDate.now());
        member.setNoShowCount(0);
        save(member);
        return member;
    }

    @Override
    public Member getByPhone(String phone) {
        return getOne(new LambdaQueryWrapper<Member>()
                .eq(Member::getPhone, phone)
                .last("LIMIT 1"));
    }

    @Override
    public boolean validatePassword(String rawPassword, String encodedPassword) {
        return passwordEncoder.matches(rawPassword, encodedPassword);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void freezeMember(Long memberId) {
        Member member = getById(memberId);
        if (member == null) {
            throw new BusinessException("会员不存在");
        }
        if (member.getStatus() == MemberStatus.FROZEN) {
            throw new BusinessException("会员已冻结");
        }
        member.setStatus(MemberStatus.FROZEN);
        updateById(member);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void unfreezeMember(Long memberId) {
        Member member = getById(memberId);
        if (member == null) {
            throw new BusinessException("会员不存在");
        }
        if (member.getStatus() != MemberStatus.FROZEN) {
            throw new BusinessException("会员不是冻结状态");
        }
        member.setStatus(MemberStatus.ACTIVE);
        updateById(member);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void recordNoShow(Long memberId) {
        Member member = getById(memberId);
        if (member == null) {
            return;
        }

        int newNoShowCount = (member.getNoShowCount() != null ? member.getNoShowCount() : 0) + 1;
        member.setNoShowCount(newNoShowCount);

        if (newNoShowCount >= 3) {
            member.setBookingFrozenUntil(LocalDateTime.now().plusDays(7));
            member.setNoShowCount(0);
        }

        updateById(member);
    }

    @Override
    public boolean isBookingFrozen(Long memberId) {
        Member member = getById(memberId);
        if (member == null) {
            return true;
        }

        if (member.getStatus() != MemberStatus.ACTIVE) {
            return true;
        }

        LocalDateTime frozenUntil = member.getBookingFrozenUntil();
        return frozenUntil != null && frozenUntil.isAfter(LocalDateTime.now());
    }
}
