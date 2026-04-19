package com.motiveschina.erp.framework.security;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;

/**
 * 认证主体标识
 * 
 * 表示认证来源（从哪里认证的），包含类型和唯一标识符：
 * - type: 认证类型（DING_USER、FACTORY_USER、JWT_TOKEN）
 * - name: 唯一标识符（钉钉用户ID、工厂账号ID、JWT token值）
 * 
 * 与 Subject 的关系：
 * - Principal 是 Subject 的组成部分
 * - Principal 表示"认证来源"
 * - Subject 表示"认证结果"（认证后是谁、有什么权限）
 * 
 * 示例：
 * Principal("DING_USER", "user001") → 钉钉用户 user001 认证来源
 * Subject(userId=123, nick="张三", permissions=[...]) → 认证后的完整信息
 */
@Data
public class Principal implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 认证类型
     */
    String type;

    /**
     * 唯一标识符（如钉钉用户ID）
     */
    String name;

    public Principal() {
    }

    public Principal(String type, String name) {
        Objects.requireNonNull(name, "name must be not null");
        Objects.requireNonNull(type, "type must be not null");
        this.name = name;
        this.type = type;
    }

    /**
     * 使用标识创建主体
     *
     * @param identify 标识（格式：type#identifier）
     */
    public Principal(String identify) {
        Objects.requireNonNull(identify, "identify must be not null");

        int idx = identify.lastIndexOf("#");
        if (idx == -1 || idx == 0) {
            this.name = identify;
            this.type = "unknown";
            return;
        }

        this.type = identify.substring(0, idx);
        this.name = identify.substring(idx + 1);
    }

    /**
     * 获取主体标识
     *
     * @return 主体标识（格式：type#identifier）
     */
    public String identity() {
        if (this.type.equals("unknown")) {
            return this.name;
        }
        return String.format("%s#%s", type, name);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Principal principal = (Principal) o;
        return Objects.equals(getName(), principal.getName()) && Objects.equals(getType(), principal.getType());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getName(), getType());
    }


}