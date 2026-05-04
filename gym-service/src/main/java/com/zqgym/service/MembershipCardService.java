package com.zqgym.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zqgym.entity.MembershipCard;

public interface MembershipCardService extends IService<MembershipCard> {

    MembershipCard getActiveCardByMemberId(Long memberId);

    MembershipCard createCard(MembershipCard card);

    void freezeCard(Long cardId, Integer freezeDays);

    void unfreezeCard(Long cardId);

    boolean canUseCard(Long memberId);

    void extendCardExpiration(Long cardId, int extendedDays);

    void deductSession(Long cardId);
}
