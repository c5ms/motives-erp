package com.motiveschina.erp.framework.security;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;

/**
 * 身份标识
 * 
 * 表示认证来源（从哪里认证的），包含类型和唯一标识符：
 * - type: 认证类型（DING_USER、FACTORY_USER、JWT_TOKEN）
 * - identifier: 唯一标识符（钉钉用户ID、工厂账号ID、JWT token值）
 * 
 * 与 UserDetails 的关系：
 * - Identification 是 UserDetails 的组成部分
 * - Identification 表示"认证来源"
 * - UserDetails 表示"认证结果"（认证后是谁、有什么权限）
 * 
 * 示例：
 * Identification("DING_USER", "user001") → 钉钉用户 user001 认证来源
 * UserDetails(userId=123, nick="张三", permissions=[...]) → 认证后的完整信息
 */
@Data
public class Identification implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 认证类型
     */
    String type;

    /**
     * 唯一标识符
     */
    String identifier;

    public Identification() {
    }

    public Identification(String type, String identifier) {
        Objects.requireNonNull(identifier, "identifier must be not null");
        Objects.requireNonNull(type, "type must be not null");
        this.identifier = identifier;
        this.type = type;
    }

    /**
     * 使用标识字符串创建身份标识
     *
     * @param identify 标识字符串（格式：type#identifier）
     */
    public Identification(String identify) {
        Objects.requireNonNull(identify, "identify must be not null");

        int idx = identify.lastIndexOf("#");
        if (idx == -1 || idx == 0) {
            this.identifier = identify;
            this.type = "unknown";
            return;
        }

        this.type = identify.substring(0, idx);
        this.identifier = identify.substring(idx + 1);
    }

    /**
     * 获取身份标识字符串
     *
     * @return 身份标识字符串（格式：type#identifier）
     */
    public String identity() {
        if (this.type.equals("unknown")) {
            return this.identifier;
        }
        return String.format("%s#%s", type, identifier);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Identification that = (Identification) o;
        return Objects.equals(getIdentifier(), that.getIdentifier()) && Objects.equals(getType(), that.getType());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getIdentifier(), getType());
    }

    /**
     * 获取名称（用于日志显示）
     *
     * @return 标识符作为名称
     */
    public String getName() {
        return this.identifier;
    }

}