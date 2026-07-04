package com.college.labBooking.dao;

import com.college.labBooking.model.Equipment;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@Repository
public class EquipmentDao {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private static final String INSERT_EQUIPMENT_SQL =
            "INSERT INTO equipment(equipment_name,category,total_quantity,available_quantity,location,description,status) VALUES(?,?,?,?,?,?,?)";

    private static final String SELECT_ALL_EQUIPMENT_SQL =
            "SELECT * FROM equipment ORDER BY equipment_id DESC";
    private static final String SELECT_EQUIPMENT_BY_ID_SQL =
            "SELECT * FROM equipment WHERE equipment_id=?";

    private static final String UPDATE_EQUIPMENT_SQL =
            "UPDATE equipment SET equipment_name=?, category=?, total_quantity=?, available_quantity=?, location=?, description=? WHERE equipment_id=?";
    private static final String DELETE_EQUIPMENT_SQL =
            "DELETE FROM equipment WHERE equipment_id=?";
    private static final String DECREASE_AVAILABLE_QUANTITY_SQL =
            "UPDATE equipment SET available_quantity = available_quantity - 1 " +
                    "WHERE equipment_id = ? AND available_quantity > 0";
    private static final String GET_AVAILABLE_QUANTITY_SQL =
            "SELECT available_quantity FROM equipment WHERE equipment_id=?";
    private static final String INCREASE_AVAILABLE_QUANTITY_SQL =
            "UPDATE equipment " +
                    "SET available_quantity = available_quantity + 1 " +
                    "WHERE equipment_id=? " +
                    "AND available_quantity < total_quantity";
    private static final String GET_TOTAL_QUANTITY_SQL =
            "SELECT total_quantity FROM equipment WHERE equipment_id=?";

    public int saveEquipment(Equipment equipment) {

        return jdbcTemplate.update(
                INSERT_EQUIPMENT_SQL,
                equipment.getEquipmentName(),
                equipment.getCategory(),
                equipment.getTotalQuantity(),
                equipment.getAvailableQuantity(),
                equipment.getLocation(),
                equipment.getDescription(),
                equipment.getStatus()
        );
    }

    public List<Equipment> getAllEquipment() {

        List<Equipment> equipmentList = jdbcTemplate.query(
                SELECT_ALL_EQUIPMENT_SQL,
                new EquipmentRowMapper()
        );

        for (Equipment equipment : equipmentList) {
            equipment.setBookingCount(
                    getBookingCount(equipment.getEquipmentId())
            );
        }

        return equipmentList;
    }

    private static class EquipmentRowMapper implements RowMapper<Equipment> {

        @Override
        public Equipment mapRow(ResultSet rs, int rowNum) throws SQLException {

            Equipment equipment = new Equipment();

            equipment.setEquipmentId(rs.getInt("equipment_id"));
            equipment.setEquipmentName(rs.getString("equipment_name"));
            equipment.setCategory(rs.getString("category"));
            equipment.setTotalQuantity(rs.getInt("total_quantity"));
            equipment.setAvailableQuantity(rs.getInt("available_quantity"));
            equipment.setLocation(rs.getString("location"));
            equipment.setDescription(rs.getString("description"));
            equipment.setStatus(rs.getString("status"));

            return equipment;
        }
    }
    public Equipment getEquipmentById(int equipmentId) {

        return jdbcTemplate.queryForObject(
                SELECT_EQUIPMENT_BY_ID_SQL,
                new EquipmentRowMapper(),
                equipmentId
        );
    }
    public int updateEquipment(Equipment equipment) {

        int oldTotal = getTotalQuantity(equipment.getEquipmentId());
        int oldAvailable = getAvailableQuantity(equipment.getEquipmentId());

        int issued = oldTotal - oldAvailable;

        int newAvailable = equipment.getTotalQuantity() - issued;

        if (newAvailable < 0) {
            newAvailable = 0;
        }

        return jdbcTemplate.update(
                UPDATE_EQUIPMENT_SQL,
                equipment.getEquipmentName(),
                equipment.getCategory(),
                equipment.getTotalQuantity(),
                newAvailable,
                equipment.getLocation(),
                equipment.getDescription(),
                equipment.getEquipmentId()
        );
    }
    public int deleteEquipment(int equipmentId) {

        return jdbcTemplate.update(
                DELETE_EQUIPMENT_SQL,
                equipmentId
        );

    }
    public int decreaseAvailableQuantity(int equipmentId) {

        return jdbcTemplate.update(
                DECREASE_AVAILABLE_QUANTITY_SQL,
                equipmentId
        );
    }
    public int getAvailableQuantity(int equipmentId) {

        return jdbcTemplate.queryForObject(
                GET_AVAILABLE_QUANTITY_SQL,
                Integer.class,
                equipmentId
        );
    }
    public int increaseAvailableQuantity(int equipmentId) {

        return jdbcTemplate.update(
                INCREASE_AVAILABLE_QUANTITY_SQL,
                equipmentId
        );
    }
    public int getTotalEquipment() {

        String sql = "SELECT COUNT(*) FROM equipment";

        return jdbcTemplate.queryForObject(sql, Integer.class);
    }

    public int getAvailableEquipment() {

        String sql = "SELECT SUM(available_quantity) FROM equipment";

        Integer count = jdbcTemplate.queryForObject(sql, Integer.class);

        return count == null ? 0 : count;
    }
    public int getTotalQuantity(int equipmentId) {

        Integer quantity = jdbcTemplate.queryForObject(
                GET_TOTAL_QUANTITY_SQL,
                Integer.class,
                equipmentId
        );

        return quantity == null ? 0 : quantity;
    }
    public int getBookingCount(int equipmentId) {

        String sql = "SELECT COUNT(*) FROM bookings WHERE equipment_id=?";

        Integer count = jdbcTemplate.queryForObject(
                sql,
                Integer.class,
                equipmentId
        );

        return count == null ? 0 : count;
    }
    public int deactivateEquipment(int equipmentId) {

        String sql = "UPDATE equipment SET status='Inactive' WHERE equipment_id=?";

        return jdbcTemplate.update(sql, equipmentId);
    }
    public List<Equipment> getActiveEquipment() {

        String sql =
                "SELECT * FROM equipment " +
                        "WHERE status='Active' " +
                        "ORDER BY equipment_id DESC";

        List<Equipment> equipmentList = jdbcTemplate.query(
                sql,
                new EquipmentRowMapper()
        );

        for (Equipment equipment : equipmentList) {
            equipment.setBookingCount(
                    getBookingCount(equipment.getEquipmentId())
            );
        }

        return equipmentList;
    }
    public int activateEquipment(int equipmentId) {

        String sql = "UPDATE equipment SET status='Active' WHERE equipment_id=?";

        return jdbcTemplate.update(sql, equipmentId);
    }
    public int getIssuedQuantity(int equipmentId) {

        return getTotalQuantity(equipmentId)
                - getAvailableQuantity(equipmentId);

    }
}