package edu.software.PBL_Management_System.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@Entity
@Table(name = "user")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"}) //懒加载序列依赖
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;        //用户id
    private String username;
    private String email;
    private String phone;
    private String password;
    private String avatarUrl; //头像URL地址
    private String usertype; //用户角色，expert（专家） 和 publisher（发布方）
}
