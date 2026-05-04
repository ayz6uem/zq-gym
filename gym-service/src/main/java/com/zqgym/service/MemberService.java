package com.zqgym.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zqgym.entity.Member;

public interface MemberService extends IService<Member> {

    Member register(Member member);

    Member getByPhone(String phone);

    boolean validatePassword(String rawPassword, String encodedPassword);

    void freezeMember(Long memberId);

    void unfreezeMember(Long memberId);

    void recordNoShow(Long memberId);

    boolean isBookingFrozen(Long memberId);
}
