package pl.edu.shop.user.service;

import pl.edu.shop.user.domain.User;

public interface UserService {
    User getByEmail(String email);
}
