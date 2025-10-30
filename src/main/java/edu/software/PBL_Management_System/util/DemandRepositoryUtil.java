package edu.software.PBL_Management_System.util;


import edu.software.PBL_Management_System.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DemandRepositoryUtil extends JpaRepository<User, Long> {
    //本质是UserRepository
    //这是需求方面的User用法，不确定登录那边的代码，所以这么写

}
