package com.example.useradmin.service;

import com.example.useradmin.entity.Attendance;
import com.example.useradmin.entity.User;
import com.example.useradmin.repository.AttendanceRepository;
import com.example.useradmin.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class AttendanceService {

    @Autowired
    private AttendanceRepository attendanceRepository;

    @Autowired
    private UserRepository userRepository;

    // 获取所有考勤记录
    public List<Attendance> getAllAttendance() {
        return attendanceRepository.findAll();
    }

    // 根据ID获取考勤记录
    public Optional<Attendance> getAttendanceById(Long id) {
        return attendanceRepository.findById(id);
    }

    // 添加考勤记录
    public Attendance addAttendance(Attendance attendance) {
        // 检查是否已存在相同员工同一天的考勤记录
        Optional<Attendance> existing = attendanceRepository.findByEmployeeIdAndAttendanceDate(
            attendance.getEmployeeId(), attendance.getAttendanceDate());
        
        if (existing.isPresent()) {
            throw new RuntimeException("该员工在" + attendance.getAttendanceDate() + "已有考勤记录");
        }

        // 计算工作时长
        if (attendance.getCheckInTime() != null && attendance.getCheckOutTime() != null) {
            long minutes = ChronoUnit.MINUTES.between(attendance.getCheckInTime(), attendance.getCheckOutTime());
            attendance.setWorkHours(LocalTime.of((int) (minutes / 60), (int) (minutes % 60)));
        }

        return attendanceRepository.save(attendance);
    }

    // 更新考勤记录
    public Attendance updateAttendance(Attendance attendance) {
        if (!attendanceRepository.existsById(attendance.getId())) {
            throw new RuntimeException("考勤记录不存在");
        }

        // 重新计算工作时长
        if (attendance.getCheckInTime() != null && attendance.getCheckOutTime() != null) {
            long minutes = ChronoUnit.MINUTES.between(attendance.getCheckInTime(), attendance.getCheckOutTime());
            attendance.setWorkHours(LocalTime.of((int) (minutes / 60), (int) (minutes % 60)));
        }

        return attendanceRepository.save(attendance);
    }

    // 删除考勤记录
    public void deleteAttendance(Long id) {
        if (!attendanceRepository.existsById(id)) {
            throw new RuntimeException("考勤记录不存在");
        }
        attendanceRepository.deleteById(id);
    }

    // 根据搜索条件查询考勤记录
    public List<Attendance> searchAttendance(String employeeId, String username, String status, 
                                           LocalDate startDate, LocalDate endDate) {
        return attendanceRepository.findBySearchCriteria(employeeId, username, status, startDate, endDate);
    }

    // 根据员工号查询考勤记录
    public List<Attendance> getAttendanceByEmployeeId(String employeeId) {
        return attendanceRepository.findByEmployeeId(employeeId);
    }

    // 根据用户名查询考勤记录
    public List<Attendance> getAttendanceByUsername(String username) {
        return attendanceRepository.findByUsername(username);
    }

    // 根据日期范围查询考勤记录
    public List<Attendance> getAttendanceByDateRange(LocalDate startDate, LocalDate endDate) {
        return attendanceRepository.findByAttendanceDateBetween(startDate, endDate);
    }

    // 获取考勤统计信息
    public Map<String, Long> getAttendanceStatistics(String employeeId, LocalDate startDate, LocalDate endDate) {
        List<Object[]> results = attendanceRepository.countAttendanceStatusByEmployee(employeeId, startDate, endDate);
        return results.stream()
                .collect(Collectors.toMap(
                    result -> (String) result[0],
                    result -> (Long) result[1]
                ));
    }

    // 获取全局考勤统计信息
    public Map<String, Long> getGlobalAttendanceStatistics(LocalDate startDate, LocalDate endDate) {
        List<Object[]> results = attendanceRepository.countAttendanceStatusByDateRange(startDate, endDate);
        return results.stream()
                .collect(Collectors.toMap(
                    result -> (String) result[0],
                    result -> (Long) result[1]
                ));
    }

    // 批量添加考勤记录（用于初始化数据）
    public void batchAddAttendance(List<Attendance> attendanceList) {
        for (Attendance attendance : attendanceList) {
            // 检查是否已存在
            Optional<Attendance> existing = attendanceRepository.findByEmployeeIdAndAttendanceDate(
                attendance.getEmployeeId(), attendance.getAttendanceDate());
            
            if (!existing.isPresent()) {
                // 计算工作时长
                if (attendance.getCheckInTime() != null && attendance.getCheckOutTime() != null) {
                    long minutes = ChronoUnit.MINUTES.between(attendance.getCheckInTime(), attendance.getCheckOutTime());
                    attendance.setWorkHours(LocalTime.of((int) (minutes / 60), (int) (minutes % 60)));
                }
                attendanceRepository.save(attendance);
            }
        }
    }

    // 生成模拟考勤数据
    public void generateMockAttendanceData() {
        List<User> users = userRepository.findAll();
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusDays(29); // 近30天

        for (User user : users) {
            for (LocalDate date = startDate; !date.isAfter(endDate); date = date.plusDays(1)) {
                // 跳过周末
                if (date.getDayOfWeek().getValue() >= 6) {
                    continue;
                }

                // 检查是否已存在该日期的考勤记录
                Optional<Attendance> existing = attendanceRepository.findByEmployeeIdAndAttendanceDate(
                    user.getEmployeeId(), date);
                
                if (existing.isPresent()) {
                    continue;
                }

                // 生成随机考勤状态
                String status = generateRandomStatus();
                Attendance attendance = new Attendance();
                attendance.setEmployeeId(user.getEmployeeId());
                attendance.setUsername(user.getUsername());
                attendance.setAttendanceDate(date);
                attendance.setStatus(status);

                // 根据状态设置打卡时间
                if (!"缺勤".equals(status) && !"请假".equals(status)) {
                    attendance.setCheckInTime(generateCheckInTime(status));
                    attendance.setCheckOutTime(generateCheckOutTime(status));
                    
                    // 计算工作时长
                    if (attendance.getCheckInTime() != null && attendance.getCheckOutTime() != null) {
                        long minutes = ChronoUnit.MINUTES.between(attendance.getCheckInTime(), attendance.getCheckOutTime());
                        attendance.setWorkHours(LocalTime.of((int) (minutes / 60), (int) (minutes % 60)));
                    }
                }

                if ("请假".equals(status)) {
                    attendance.setLeaveType(generateLeaveType());
                    attendance.setRemarks("系统生成的模拟请假数据");
                }

                attendanceRepository.save(attendance);
            }
        }
    }

    private String generateRandomStatus() {
        double rand = Math.random();
        if (rand < 0.06) return "缺勤";
        else if (rand < 0.10) return "请假";
        else if (rand < 0.20) return "迟到";
        else if (rand < 0.28) return "早退";
        else return "正常";
    }

    private LocalTime generateCheckInTime(String status) {
        LocalTime baseTime = LocalTime.of(9, 0); // 标准上班时间9:00
        if ("迟到".equals(status)) {
            // 迟到时间：9:01-10:00
            int minutes = 1 + (int) (Math.random() * 59);
            return baseTime.plusMinutes(minutes);
        }
        // 正常或早退情况，8:30-9:00之间
        int minutes = (int) (Math.random() * 30);
        return baseTime.minusMinutes(30 - minutes);
    }

    private LocalTime generateCheckOutTime(String status) {
        LocalTime baseTime = LocalTime.of(18, 0); // 标准下班时间18:00
        if ("早退".equals(status)) {
            // 早退时间：16:00-17:59
            int minutes = (int) (Math.random() * 120);
            return baseTime.minusMinutes(120 - minutes);
        }
        // 正常或迟到情况，18:00-19:00之间
        int minutes = (int) (Math.random() * 60);
        return baseTime.plusMinutes(minutes);
    }

    private String generateLeaveType() {
        String[] leaveTypes = {"病假", "事假", "年假", "调休", "婚假", "产假"};
        return leaveTypes[(int) (Math.random() * leaveTypes.length)];
    }
}



