package com.example.useradmin.repository;

import com.example.useradmin.entity.Attendance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface AttendanceRepository extends JpaRepository<Attendance, Long> {

    // 根据员工号查询考勤记录
    List<Attendance> findByEmployeeId(String employeeId);

    // 根据用户名查询考勤记录
    List<Attendance> findByUsername(String username);

    // 根据员工号删除考勤记录
    void deleteByEmployeeId(String employeeId);

    // 根据用户名删除考勤记录
    void deleteByUsername(String username);

    // 批量更新：当用户名变更时同步考勤记录
    @Modifying
    @org.springframework.transaction.annotation.Transactional
    @Query("update Attendance a set a.username = :newUsername where a.username = :oldUsername")
    int updateUsernameForUser(@Param("oldUsername") String oldUsername, @Param("newUsername") String newUsername);

    // 批量更新：当员工号变更时同步考勤记录
    @Modifying
    @org.springframework.transaction.annotation.Transactional
    @Query("update Attendance a set a.employeeId = :newEmployeeId where a.employeeId = :oldEmployeeId")
    int updateEmployeeIdForUser(@Param("oldEmployeeId") String oldEmployeeId, @Param("newEmployeeId") String newEmployeeId);

    // 根据日期查询考勤记录
    List<Attendance> findByAttendanceDate(LocalDate date);

    // 统计指定日期的考勤记录总数
    long countByAttendanceDate(LocalDate date);

    // 根据员工号和日期查询考勤记录
    Optional<Attendance> findByEmployeeIdAndAttendanceDate(String employeeId, LocalDate date);

    // 根据状态查询考勤记录
    List<Attendance> findByStatus(String status);

    // 根据日期范围查询考勤记录
    List<Attendance> findByAttendanceDateBetween(LocalDate startDate, LocalDate endDate);

    // 根据员工号和日期范围查询考勤记录
    List<Attendance> findByEmployeeIdAndAttendanceDateBetween(String employeeId, LocalDate startDate, LocalDate endDate);

    // 根据用户名和日期范围查询考勤记录
    List<Attendance> findByUsernameAndAttendanceDateBetween(String username, LocalDate startDate, LocalDate endDate);

    // 根据员工号、用户名和日期范围查询考勤记录（用于搜索）
    @Query("SELECT a FROM Attendance a WHERE " +
           "(:employeeId IS NULL OR a.employeeId LIKE %:employeeId%) AND " +
           "(:username IS NULL OR a.username LIKE %:username%) AND " +
           "(:status IS NULL OR a.status = :status) AND " +
           "(:startDate IS NULL OR a.attendanceDate >= :startDate) AND " +
           "(:endDate IS NULL OR a.attendanceDate <= :endDate)")
    List<Attendance> findBySearchCriteria(@Param("employeeId") String employeeId,
                                        @Param("username") String username,
                                        @Param("status") String status,
                                        @Param("startDate") LocalDate startDate,
                                        @Param("endDate") LocalDate endDate);

    // 统计某员工在指定日期范围内的考勤状态数量
    @Query("SELECT a.status, COUNT(a) FROM Attendance a WHERE a.employeeId = :employeeId AND a.attendanceDate BETWEEN :startDate AND :endDate GROUP BY a.status")
    List<Object[]> countAttendanceStatusByEmployee(@Param("employeeId") String employeeId,
                                                  @Param("startDate") LocalDate startDate,
                                                  @Param("endDate") LocalDate endDate);

    // 统计指定日期范围内的考勤状态分布
    @Query("SELECT a.status, COUNT(a) FROM Attendance a WHERE a.attendanceDate BETWEEN :startDate AND :endDate GROUP BY a.status")
    List<Object[]> countAttendanceStatusByDateRange(@Param("startDate") LocalDate startDate,
                                                   @Param("endDate") LocalDate endDate);

    // 检查指定员工在指定日期是否已有考勤记录
    boolean existsByEmployeeIdAndAttendanceDate(String employeeId, LocalDate date);
}
