package service;

import dao.UserDAO;
import model.User;

public class UserService {
    private final UserDAO userDAO = new UserDAO();

    /**
     * @return the authenticated user (id, name, position filled in)
     * @throws BusinessException if the credentials are wrong
     */
    public User login(String username, String password) {
        User user = new User();
        user.setUsername(username);
        user.setPassword(password);
        if (!userDAO.checkLogin(user)) {
            throw new BusinessException("Incorrect username and/or password!");
        }
        return user;
    }
}
