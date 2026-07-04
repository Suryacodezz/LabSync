package com.college.labBooking.dao;

import com.college.labBooking.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;

@Repository
public class UserDao {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    // ---------- Student Login ----------
    private static final String VALIDATE_STUDENT_SQL =
            "SELECT COUNT(*) FROM users WHERE username=? AND password=? AND role='STUDENT'";

    private static final String GET_STUDENT_SQL =
            "SELECT * FROM users WHERE username=? AND password=? AND role='STUDENT'";

    public boolean validateStudent(String username, String password) {

        Integer count = jdbcTemplate.queryForObject(
                VALIDATE_STUDENT_SQL,
                Integer.class,
                username,
                password
        );

        return count != null && count > 0;
    }

    public User getStudent(String username, String password) {

        try {

            return jdbcTemplate.queryForObject(
                    GET_STUDENT_SQL,
                    new UserRowMapper(),
                    username,
                    password
            );

        } catch (EmptyResultDataAccessException e) {

            return null;

        }
    }

    // ---------- Admin Login ----------
    private static final String VALIDATE_ADMIN_SQL =
            "SELECT COUNT(*) FROM users WHERE username=? AND password=? AND role='ADMIN'";

    public boolean validateAdmin(String username, String password) {

        Integer count = jdbcTemplate.queryForObject(
                VALIDATE_ADMIN_SQL,
                Integer.class,
                username,
                password
        );

        return count != null && count > 0;
    }

    // ---------- Row Mapper ----------
    private static class UserRowMapper implements RowMapper<User> {

        @Override
        public User mapRow(ResultSet rs, int rowNum) throws SQLException {

            User user = new User();

            user.setUserId(rs.getInt("user_id"));
            user.setName(rs.getString("name"));
            user.setUsername(rs.getString("username"));
            user.setPassword(rs.getString("password"));
            user.setDepartment(rs.getString("department"));
            user.setSemester(rs.getInt("semester"));
            user.setRole(rs.getString("role"));

            return user;
        }
    }
}