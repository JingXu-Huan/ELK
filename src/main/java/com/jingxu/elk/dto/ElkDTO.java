package com.jingxu.elk.dto;

/**
 * @Author jingxu
 * @Date 2025/10/21 09:29
 * @PackageName:com.jingxu.elk.dto
 * @ClassName: ElkDTO
 * @Description: TODO
 * @Version 1.0.0
 */
public class ElkDTO {
    private Name name;
    private String address;
    private byte age;
    private String email;

    public Name getName() {
        return name;
    }

    public void setName(Name name) {
        this.name = name;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public byte getAge() {
        return age;
    }

    public void setAge(byte age) {
        this.age = age;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}
