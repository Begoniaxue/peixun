package com.edu.schedule.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

/**
 * 学生DTO
 */
public class StudentDTO {

    /** 学生姓名 */
    @NotBlank(message = "学生姓名不能为空")
    private String name;

    /** 联系电话 */
    private String phone;

    /** 年龄 */
    @Min(value = 0, message = "年龄不能为负数")
    private Integer age;

    /** 备注 */
    private String remark;

    public StudentDTO() {
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public Integer getAge() {
        return age;
    }

    public void setAge(Integer age) {
        this.age = age;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}
