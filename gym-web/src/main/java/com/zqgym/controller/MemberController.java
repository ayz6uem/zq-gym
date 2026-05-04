package com.zqgym.controller;

import com.zqgym.common.result.Result;
import com.zqgym.common.security.SecurityContextUtils;
import com.zqgym.entity.Member;
import com.zqgym.entity.MembershipCard;
import com.zqgym.service.MemberService;
import com.zqgym.service.MembershipCardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "会员管理", description = "会员相关接口")
@RestController
@RequestMapping("/api/members")
@RequiredArgsConstructor
public class MemberController {

    private final MemberService memberService;
    private final MembershipCardService membershipCardService;

    @Operation(summary = "会员注册")
    @PostMapping("/register")
    public Result<Member> register(@RequestBody Member member) {
        Member registered = memberService.register(member);
        registered.setPassword(null);
        return Result.success("注册成功", registered);
    }

    @Operation(summary = "获取我的信息")
    @GetMapping("/profile")
    public Result<Member> getProfile() {
        Long userId = SecurityContextUtils.getCurrentUserId();
        Member member = memberService.getById(userId);
        if (member != null) {
            member.setPassword(null);
        }
        return Result.success(member);
    }

    @Operation(summary = "更新我的信息")
    @PutMapping("/profile")
    public Result<Member> updateProfile(@RequestBody Member member) {
        Long userId = SecurityContextUtils.getCurrentUserId();
        member.setId(userId);
        member.setPassword(null);
        member.setStatus(null);
        member.setMemberType(null);
        memberService.updateById(member);
        Member updated = memberService.getById(userId);
        updated.setPassword(null);
        return Result.success("更新成功", updated);
    }

    @Operation(summary = "获取我的会员卡")
    @GetMapping("/card")
    public Result<MembershipCard> getMyCard() {
        Long userId = SecurityContextUtils.getCurrentUserId();
        MembershipCard card = membershipCardService.getActiveCardByMemberId(userId);
        return Result.success(card);
    }

    @Operation(summary = "冻结会员卡")
    @PostMapping("/card/freeze")
    public Result<Void> freezeCard(@RequestParam(required = false) Integer freezeDays) {
        Long userId = SecurityContextUtils.getCurrentUserId();
        MembershipCard card = membershipCardService.getActiveCardByMemberId(userId);
        if (card == null) {
            return Result.error("没有激活的会员卡");
        }
        membershipCardService.freezeCard(card.getId(), freezeDays);
        return Result.success("冻结成功");
    }

    @Operation(summary = "解冻会员卡")
    @PostMapping("/card/unfreeze")
    public Result<Void> unfreezeCard() {
        Long userId = SecurityContextUtils.getCurrentUserId();
        MembershipCard card = membershipCardService.getOne(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<MembershipCard>()
                .eq(MembershipCard::getMemberId, userId)
                .eq(MembershipCard::getStatus, com.zqgym.entity.enums.CardStatus.FROZEN)
                .last("LIMIT 1")
        );
        if (card == null) {
            return Result.error("没有冻结的会员卡");
        }
        membershipCardService.unfreezeCard(card.getId());
        return Result.success("解冻成功");
    }
}
