package com.marketing.infrastructure.persistence.repository;

import com.marketing.domain.user.model.User;
import com.marketing.domain.user.model.User.UserLevel;
import com.marketing.domain.user.repository.UserRepository;
import com.marketing.infrastructure.persistence.entity.UserDO;
import com.marketing.infrastructure.persistence.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class UserRepositoryImpl implements UserRepository {
    private final UserMapper userMapper;

    @Override
    public User findById(Long id) {
        UserDO userDO = userMapper.selectById(id);
        return convertToDomain(userDO);
    }

    @Override
    public void save(User user) {
        UserDO userDO = convertToEntity(user);
        userMapper.insert(userDO);
        user.setUserId(userDO.getId());
    }

    @Override
    public void update(User user) {
        UserDO userDO = convertToEntity(user);
        userMapper.updateById(userDO);
    }

    private User convertToDomain(UserDO userDO) {
        if (userDO == null) {
            return null;
        }
        User user = new User();
        user.setUserId(userDO.getId());
        user.setNickname(userDO.getNickname());
        user.setPhone(userDO.getPhone());
        user.setLevel(UserLevel.valueOf(userDO.getLevel()));
        user.setPoints(userDO.getPoints());
        return user;
    }

    private UserDO convertToEntity(User user) {
        UserDO userDO = new UserDO();
        userDO.setId(user.getUserId());
        userDO.setNickname(user.getNickname());
        userDO.setPhone(user.getPhone());
        userDO.setLevel(user.getLevel().name());
        userDO.setPoints(user.getPoints());
        return userDO;
    }
}