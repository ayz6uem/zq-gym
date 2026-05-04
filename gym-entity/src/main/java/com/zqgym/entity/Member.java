package com.zqgym.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.zqgym.entity.enums.MemberStatus;
import com.zqgym.entity.enums.MemberType;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("t_member")
public class Member implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;

    private String phone;

    private String email;

    private String password;

    private String gender;

    private LocalDate birthday;

    private String avatar;

    private String emergencyContact;

    private String emergencyPhone;

    @TableField("member_type")
    private MemberType memberType;

    private MemberStatus status;

    private LocalDate joinDate;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

    @TableLogic
    private Integer deleted;

    private Integer noShowCount;

    private LocalDateTime bookingFrozenUntil;
}
