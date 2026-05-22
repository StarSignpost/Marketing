package com.marketing.domain.user.repository;

import com.marketing.domain.user.model.User;

public interface UserRepository {
    User findById(Long id);
    void save(User user);
    void update(User user);
}
