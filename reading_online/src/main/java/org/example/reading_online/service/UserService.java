package org.example.reading_online.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import org.example.reading_online.model.dto.user.request.UserCreateDTO;
import org.example.reading_online.model.dto.user.request.UserRegisterDTO;
import org.example.reading_online.model.dto.user.request.UserUpdateDTO;
import org.example.reading_online.model.pojo.User;
import org.example.reading_online.model.vo.CommentVO;
import org.example.reading_online.security.config.CustomUserDetails;
import org.springframework.security.core.userdetails.UserDetails;

public interface UserService extends IService<User> {
    User registerUser(UserRegisterDTO userDTO);


    UserDetails loadUserByUsername(String username);

    CommentVO.UserInfo getUserInfo(Long userId);

    User getById(Long userId);

    // 新增方法：更新用户角色
    void updateUserRole(Long userId, String role);

    Page<User> getUsers(Integer page, Integer size);
    User createUser(UserCreateDTO dto);
    User updateUser(Long id, UserUpdateDTO dto);
    void deleteUser(Long id);
    void updateEnabled(Long id, Integer enabled);
    void updatePassword(Long id, String oldPassword, String newPassword, CustomUserDetails userDetails);
    void updateAvatar(Long id, String base64Image, CustomUserDetails userDetails);
}