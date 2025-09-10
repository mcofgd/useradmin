package com.example.useradmin.service;

import com.example.useradmin.entity.User;
import com.example.useradmin.entity.Attendance;
import com.example.useradmin.repository.UserRepository;
import com.example.useradmin.repository.AttendanceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.HashSet;
import java.util.concurrent.locks.ReentrantLock;

/**
 * 数据同步服务
 * 负责模拟数据与MySQL数据库的同步
 */
@Service
public class DataSyncService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AttendanceRepository attendanceRepository;

    private final Random random = new Random();

    // 防并发重入锁，避免同步过程并发导致的唯一约束冲突
    private final ReentrantLock syncLock = new ReentrantLock();

    /**
     * 手动触发数据同步 - 清空数据库后导入界面数据
     */
    @Transactional(rollbackFor = Exception.class)
    public void syncData() {
        if (!syncLock.tryLock()) {
            throw new RuntimeException("同步任务正在执行，请稍后再试");
        }
        try {
            System.out.println("🔄 开始数据同步（清空数据库并导入界面数据）...");
            
            // 1. 清空现有数据（使用批量删除以提升性能）
            System.out.println("🗑️ 正在清空现有数据...");
            attendanceRepository.deleteAllInBatch();
            userRepository.deleteAllInBatch();
            System.out.println("✅ 已清空现有数据");
            
            // 2. 重新生成3000条用户数据（模拟界面数据）
            generateAllUserData();
            
            // 3. 同步生成考勤记录（重置后无需exist校验，采用批量插入）
            syncAttendanceDataFast(true);
            
            System.out.println("✅ 数据同步完成！已清空数据库并导入新的界面数据");
        } catch (Exception e) {
            System.err.println("❌ 数据同步失败: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("数据库同步失败: " + e.getMessage(), e);
        } finally {
            syncLock.unlock();
        }
    }

    /**
     * 强制重新生成所有数据 - 重置3000条数据并同步重置考勤记录
     */
    @Transactional(rollbackFor = Exception.class)
    public void forceRegenerateData() {
        if (!syncLock.tryLock()) {
            throw new RuntimeException("同步任务正在执行，请稍后再试");
        }
        try {
            System.out.println("🔄 开始强制重新生成数据（重置3000条数据并同步重置考勤记录）...");
            
            // 1. 清空现有数据（包括用户和考勤记录，使用批量删除）
            System.out.println("🗑️ 正在清空现有数据（用户和考勤记录）...");
            attendanceRepository.deleteAllInBatch();
            userRepository.deleteAllInBatch();
            System.out.println("✅ 已清空现有数据（用户和考勤记录）");
            
            // 2. 重新生成3000条用户数据
            generateAllUserData();
            
            // 3. 同步重置考勤记录（跳过exist校验，批量插入）
            syncAttendanceDataFast(true);
            
            System.out.println("✅ 数据强制重新生成完成！已重置3000条用户数据并同步重置考勤记录");
        } catch (Exception e) {
            System.err.println("❌ 数据强制重新生成失败: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("数据强制重新生成失败: " + e.getMessage(), e);
        } finally {
            syncLock.unlock();
        }
    }

    /**
     * 从界面数据同步到数据库 - 清空数据库后导入界面数据
     */
    @Transactional(rollbackFor = Exception.class)
    public void syncFromInterfaceData() {
        if (!syncLock.tryLock()) {
            throw new RuntimeException("同步任务正在执行，请稍后再试");
        }
        try {
            System.out.println("🔄 开始从界面数据同步到数据库...");
            
            // 1. 清空现有数据（使用批量删除）
            System.out.println("🗑️ 正在清空现有数据...");
            attendanceRepository.deleteAllInBatch();
            userRepository.deleteAllInBatch();
            System.out.println("✅ 已清空现有数据");
            
            // 2. 生成界面数据（3000条用户数据）
            generateAllUserData();
            
            // 3. 为所有用户生成考勤记录（跳过exist校验，批量插入）
            syncAttendanceDataFast(true);
            
            System.out.println("✅ 界面数据同步完成！已清空数据库并导入界面数据");
            // 输出当天考勤记录数量，便于验证
            long todayCount = attendanceRepository.countByAttendanceDate(LocalDate.now());
            System.out.println("📅 今日考勤记录数: " + todayCount);
        } catch (Exception e) {
            System.err.println("❌ 界面数据同步失败: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("界面数据同步失败: " + e.getMessage(), e);
        } finally {
            syncLock.unlock();
        }
    }

    /**
     * 同步用户数据
     */
    private void syncUserData() {
        long userCount = userRepository.count();
        System.out.println("📊 当前用户数据量: " + userCount);
        
        if (userCount < 3000) {
            System.out.println("📝 开始补充用户数据...");
            generateAdditionalUsers((int)(3000 - userCount));
        } else {
            System.out.println("✅ 用户数据已充足");
        }
    }

    /**
     * 同步考勤数据（原方法）
     */
    private void syncAttendanceData() {
        try {
            LocalDate today = LocalDate.now();
            LocalDate startDate = today.minusDays(30); // 生成最近30天的考勤数据
            
            List<User> users = userRepository.findAll();
            System.out.println("📊 开始同步考勤数据，用户数量: " + users.size());
            
            int successCount = 0;
            int errorCount = 0;
            
            for (User user : users) {
                try {
                    generateAttendanceForUser(user, startDate, today);
                    successCount++;
                    if (successCount % 100 == 0) {
                        System.out.println("📝 已为 " + successCount + " 个用户生成考勤数据...");
                    }
                } catch (Exception e) {
                    errorCount++;
                    System.err.println("❌ 为用户 " + user.getUsername() + " 生成考勤数据失败: " + e.getMessage());
                }
            }
            
            System.out.println("✅ 考勤数据同步完成！成功: " + successCount + " 个用户，失败: " + errorCount + " 个用户");
        } catch (Exception e) {
            System.err.println("❌ 考勤数据同步失败: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("考勤数据同步失败: " + e.getMessage(), e);
        }
    }

    // ===== 新增：高性能考勤同步（支持跳过存在性检查 + 批量保存） =====
    private void syncAttendanceDataFast(boolean skipExistsCheck) {
        try {
            LocalDate today = LocalDate.now();
            LocalDate startDate = today.minusDays(30);
            List<User> users = userRepository.findAll();
            System.out.println("⚡ 开始高性能同步考勤数据，用户数量: " + users.size());

            final int batchSize = 1000;
            int buffered = 0;
            List<Attendance> buffer = new java.util.ArrayList<>(batchSize);

            for (User user : users) {
                LocalDate currentDate = startDate;
                while (!currentDate.isAfter(today)) {
                    if (currentDate.getDayOfWeek().getValue() <= 5) { // 工作日
                        if (!skipExistsCheck) {
                            if (attendanceRepository.existsByEmployeeIdAndAttendanceDate(user.getEmployeeId(), currentDate)) {
                                currentDate = currentDate.plusDays(1);
                                continue;
                            }
                        }
                        Attendance attendance = generateAttendanceRecord(user, currentDate);
                        buffer.add(attendance);
                        buffered++;
                        if (buffered % batchSize == 0) {
                            attendanceRepository.saveAll(buffer);
                            buffer.clear();
                            System.out.println("💾 批量写入考勤记录: " + buffered);
                        }
                    }
                    currentDate = currentDate.plusDays(1);
                }
            }
            if (!buffer.isEmpty()) {
                attendanceRepository.saveAll(buffer);
                System.out.println("💾 批量写入余下考勤记录: " + buffer.size());
                buffer.clear();
            }
            System.out.println("✅ 高性能考勤同步完成，总写入记录: " + buffered);
        } catch (Exception e) {
            System.err.println("❌ 高性能考勤同步失败: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("高性能考勤同步失败: " + e.getMessage(), e);
        }
    }

    /**
     * 为指定用户生成考勤数据
     */
    private void generateAttendanceForUser(User user, LocalDate startDate, LocalDate endDate) {
        LocalDate currentDate = startDate;
        
        while (!currentDate.isAfter(endDate)) {
            // 跳过周末
            if (currentDate.getDayOfWeek().getValue() <= 5) {
                // 检查是否已存在该日期的考勤记录
                if (!attendanceRepository.existsByEmployeeIdAndAttendanceDate(
                        user.getEmployeeId(), currentDate)) {
                    
                    Attendance attendance = generateAttendanceRecord(user, currentDate);
                    attendanceRepository.save(attendance);
                }
            }
            currentDate = currentDate.plusDays(1);
        }
    }

    /**
     * 生成单条考勤记录
     */
    private Attendance generateAttendanceRecord(User user, LocalDate date) {
        Attendance attendance = new Attendance();
        attendance.setEmployeeId(user.getEmployeeId());
        attendance.setUsername(user.getUsername());
        attendance.setAttendanceDate(date);
        
        // 生成考勤状态 - 使用权重分布
        String status = generateAttendanceStatus();
        attendance.setStatus(status);
        
        // 根据状态生成相应的时间
        switch (status) {
            case "正常":
                // 上班 8:00-8:30
                attendance.setCheckInTime(LocalTime.of(8, 0).plusMinutes(random.nextInt(31)));
                // 下班 17:30-18:00（0..30 分钟）
                attendance.setCheckOutTime(LocalTime.of(17, 30).plusMinutes(random.nextInt(31)));
                // 工时 8:30-9:00（0..30 分钟）
                attendance.setWorkHours(LocalTime.of(8, 30).plusMinutes(random.nextInt(31)));
                break;
            case "迟到":
                // 上班 8:31-9:30（+0..59 分钟）
                attendance.setCheckInTime(LocalTime.of(8, 31).plusMinutes(random.nextInt(60)));
                attendance.setCheckOutTime(LocalTime.of(17, 30).plusMinutes(random.nextInt(31)));
                // 工时 8:00-8:30
                attendance.setWorkHours(LocalTime.of(8, 0).plusMinutes(random.nextInt(31)));
                attendance.setRemarks("迟到");
                break;
            case "早退":
                // 上班 8:00-8:30
                attendance.setCheckInTime(LocalTime.of(8, 0).plusMinutes(random.nextInt(31)));
                // 下班 16:00-17:30（+0..90 分钟）
                attendance.setCheckOutTime(LocalTime.of(16, 0).plusMinutes(random.nextInt(91)));
                // 工时 7:30-8:29（+0..59 分钟）
                attendance.setWorkHours(LocalTime.of(7, 30).plusMinutes(random.nextInt(60)));
                attendance.setRemarks("早退");
                break;
            case "请假":
                String[] leaveTypes = {"病假", "事假", "年假", "调休"};
                attendance.setLeaveType(leaveTypes[random.nextInt(leaveTypes.length)]);
                attendance.setRemarks("请假");
                // 请假/缺勤无上下班时间和工时
                attendance.setCheckInTime(null);
                attendance.setCheckOutTime(null);
                attendance.setWorkHours(null);
                break;
            case "缺勤":
                attendance.setRemarks("缺勤");
                attendance.setCheckInTime(null);
                attendance.setCheckOutTime(null);
                attendance.setWorkHours(null);
                break;
        }
        
        return attendance;
    }
    
    /**
     * 生成考勤状态 - 使用权重分布
     */
    private String generateAttendanceStatus() {
        int rand = random.nextInt(100);
        // 90% 正常，5% 迟到，3% 早退，1% 请假，1% 缺勤
        if (rand < 90) {
            return "正常"; // 90%
        } else if (rand < 95) {
            return "迟到"; // 5%
        } else if (rand < 98) {
            return "早退"; // 3%
        } else if (rand < 99) {
            return "请假"; // 1%
        } else {
            return "缺勤"; // 1%
        }
    }

    /**
     * 生成额外的用户数据
     */
    private void generateAdditionalUsers(int count) {
        // 与前端保持一致的部门集合（8个）
        String[] departments = {"研发部", "市场部", "人事部", "财务部", "运营部", "产品部", "设计部", "客服部"};
        String[] roles = {"管理员", "普通用户"};
        // 使用省级名称，保证与 ECharts 中国地图匹配
        String[] provinces = {"河北", "山西", "辽宁", "吉林", "黑龙江", "江苏", "浙江", "安徽", "福建", "江西", "山东", "河南", "湖北", "湖南", "广东", "海南", "四川", "贵州", "云南", "陕西", "甘肃", "青海", "台湾", "内蒙古", "广西", "西藏", "宁夏", "新疆", "北京", "天津", "上海", "重庆", "香港", "澳门"};
        
        Set<String> usedEmployeeIds = new HashSet<>();
        Set<String> usedUsernames = new HashSet<>();
        
        // 获取现有的员工号和用户名
        List<User> existingUsers = userRepository.findAll();
        for (User user : existingUsers) {
            usedEmployeeIds.add(user.getEmployeeId());
            usedUsernames.add(user.getUsername());
        }
        
        for (int i = 1; i <= count; i++) {
            User user = new User();
            
            // 生成唯一的员工号
            String department = pickWeightedDepartment();
            String employeeId = generateUniqueEmployeeId(usedEmployeeIds, department);
            
            // 生成唯一的用户名
            String username = generateUniqueUsername(usedUsernames);
            
            user.setEmployeeId(employeeId);
            user.setUsername(username);
            user.setPassword("123456");
            user.setRole(roles[random.nextInt(roles.length)]);
            user.setDepartment(department);
            user.setLink("138" + String.format("%08d", 10000000 + random.nextInt(89999999)));
            user.setAddress(provinces[random.nextInt(provinces.length)]);
            
            // 生成年龄和生日
            int age = 22 + (int)(random.nextGaussian() * 8 + 8);
            age = Math.max(22, Math.min(60, age));
            
            LocalDate currentDate = LocalDate.now();
            LocalDate birthday = currentDate.minusYears(age)
                    .minusDays(random.nextInt(365));
            user.setBirthday(birthday);
            user.setAge(age);
            
            userRepository.save(user);
            if (i % 100 == 0) {
                System.out.println("📝 已生成 " + i + " 条额外用户数据...");
            }
        }
        
        System.out.println("✅ 额外用户数据生成完成，共生成 " + count + " 条");
    }

    /**
     * 生成所有用户数据（3000条）
     */
    private void generateAllUserData() {
        System.out.println("📝 开始生成3000条用户数据...");
        
        // 与前端保持一致的部门集合（8个）
        String[] departments = {"研发部", "市场部", "人事部", "财务部", "运营部", "产品部", "设计部", "客服部"};
        String[] roles = {"管理员", "普通用户"};
        // 使用省级名称，保证与 ECharts 中国地图匹配
        String[] provinces = {"河北", "山西", "辽宁", "吉林", "黑龙江", "江苏", "浙江", "安徽", "福建", "江西", "山东", "河南", "湖北", "湖南", "广东", "海南", "四川", "贵州", "云南", "陕西", "甘肃", "青海", "台湾", "内蒙古", "广西", "西藏", "宁夏", "新疆", "北京", "天津", "上海", "重庆", "香港", "澳门"};
        
        Set<String> usedEmployeeIds = new HashSet<>();
        Set<String> usedUsernames = new HashSet<>();
        
        // 批量处理，每100条提交一次事务
        int batchSize = 100;
        int successCount = 0;
        int retryCount = 0;
        int maxRetries = 3;
        
        for (int i = 1; i <= 3000; i++) {
            User user = new User();
            
            // 生成唯一的员工号
            String department = pickWeightedDepartment();
            String employeeId = generateUniqueEmployeeId(usedEmployeeIds, department);
            
            // 生成唯一的用户名
            String username = generateUniqueUsername(usedUsernames);
            
            user.setEmployeeId(employeeId);
            user.setUsername(username);
            user.setPassword("123456");
            user.setRole(roles[random.nextInt(roles.length)]);
            user.setDepartment(department);
            user.setLink("138" + String.format("%08d", 10000000 + random.nextInt(89999999)));
            user.setAddress(provinces[random.nextInt(provinces.length)]);
            
            // 生成年龄和生日
            int age = 22 + (int)(random.nextGaussian() * 8 + 8);
            age = Math.max(22, Math.min(60, age));
            
            LocalDate currentDate = LocalDate.now();
            LocalDate birthday = currentDate.minusYears(age)
                    .minusDays(random.nextInt(365));
            user.setBirthday(birthday);
            user.setAge(age);
            
            userRepository.save(user);
            successCount++;
            if (successCount % 500 == 0) {
                System.out.println("📝 已生成 " + successCount + " 条用户数据...");
            }
        }
        
        System.out.println("🌟 3000 条用户数据生成完毕！成功生成: " + successCount + " 条");
    }

    /**
     * 生成员工号
     */
    private String generateEmployeeId(int index, String department) {
        String deptCode;
        switch (department) {
            case "研发部": deptCode = "RD"; break;
            case "市场部": deptCode = "MK"; break;
            case "人事部": deptCode = "HR"; break;
            case "财务部": deptCode = "FN"; break;
            case "运营部": deptCode = "OP"; break;
            case "产品部": deptCode = "PD"; break;
            case "设计部": deptCode = "DS"; break;
            case "客服部": deptCode = "CS"; break;
            default: deptCode = "EMP"; break;
        }
        
        int currentYear = LocalDate.now().getYear();
        // 使用更大的随机数范围避免重复
        int randomSuffix = random.nextInt(99999);
        String sequence = String.format("%05d", randomSuffix);
        return deptCode + currentYear + sequence;
    }

    /**
     * 按权重选择部门，权重与前端保持一致
     * 研发部 28%，市场部 15%，人事部 6%，财务部 8%，运营部 12%，产品部 15%，设计部 10%，客服部 6%
     */
    private String pickWeightedDepartment() {
        int r = random.nextInt(10000); // 放大到 10000，提升精度
        int acc = 0;
        // 研发部 0-2799
        acc += 2800; if (r < acc) return "研发部";
        // 市场部 2800-4299
        acc += 1500; if (r < acc) return "市场部";
        // 人事部 4300-4899
        acc += 600;  if (r < acc) return "人事部";
        // 财务部 4900-5699
        acc += 800;  if (r < acc) return "财务部";
        // 运营部 5700-6899
        acc += 1200; if (r < acc) return "运营部";
        // 产品部 6900-8399
        acc += 1500; if (r < acc) return "产品部";
        // 设计部 8400-9399
        acc += 1000; if (r < acc) return "设计部";
        // 客服部 9400-9999
        return "客服部";
    }

    /**
     * 在内存中确保员工号唯一
     */
    private String generateUniqueEmployeeId(Set<String> usedEmployeeIds, String department) {
        String employeeId;
        int attempts = 0;
        do {
            // index 不重要，generateEmployeeId 只用 department 和随机数
            employeeId = generateEmployeeId(attempts, department);
            attempts++;
        } while (usedEmployeeIds.contains(employeeId) || userRepository.existsByEmployeeId(employeeId));
        usedEmployeeIds.add(employeeId);
        return employeeId;
    }

    /**
     * 在内存中确保用户名唯一；如重名则追加随机后缀
     */
    private String generateUniqueUsername(Set<String> usedUsernames) {
        String base = generateChineseName();
        String candidate = base;
        int attempts = 0;
        while (usedUsernames.contains(candidate) || userRepository.existsByUsername(candidate)) {
            // 使用 4 位数字后缀，显著降低碰撞概率
            candidate = base + String.format("%04d", random.nextInt(10000));
            attempts++;
            if (attempts > 5) {
                // 进一步扰动 base，避免极端情况下无限循环
                base = generateChineseName();
                candidate = base + String.format("%04d", random.nextInt(10000));
            }
        }
        usedUsernames.add(candidate);
        return candidate;
    }

    /**
     * 生成中文姓名
     */
    private String generateChineseName() {
        String[] surnames = {"王", "李", "张", "刘", "陈", "杨", "黄", "赵", "吴", "周", "徐", "孙", "马", "朱", "胡", "郭", "何", "林", "罗", "高", "梁", "郑", "谢", "宋", "唐", "许", "韩", "冯", "邓", "曹", "彭", "曾", "萧", "田", "董", "袁", "潘", "于", "蒋", "蔡", "余", "杜", "叶", "程", "苏", "魏", "吕", "丁", "任", "沈", "姚", "卢", "姜", "崔", "钟", "谭", "陆", "汪", "范", "金", "石", "廖", "贾", "夏", "韦", "付", "方", "白", "邹", "孟", "熊", "秦", "邱", "江", "尹", "薛", "闫", "段", "雷", "侯", "龙", "史", "陶", "黎", "贺", "顾", "毛", "郝", "龚", "邵"};
        String[] maleNames = {"伟", "强", "磊", "军", "勇", "涛", "明", "超", "亮", "华", "建", "文", "杰", "峰", "辉", "鹏", "飞", "龙", "虎", "豹", "鹰", "翔", "宇", "天", "海", "山", "川", "河", "江", "湖", "海", "洋", "星", "月", "日", "光", "辉", "耀", "灿", "煌", "瑞", "祥", "福", "禄", "寿", "康", "宁", "安", "泰", "顺", "利", "成", "功", "达", "通", "智", "慧", "聪", "敏", "捷", "迅", "速", "快", "疾", "风", "雷", "电", "火", "炎", "阳", "刚", "毅", "坚", "韧", "恒", "久", "远", "长", "高", "深", "广", "博", "大", "宏", "伟", "雄", "豪", "杰", "英", "俊", "帅", "酷", "威", "武", "勇", "猛", "烈", "强", "壮", "健", "康", "福", "禄", "寿", "喜", "乐", "欢", "笑", "歌", "舞", "诗", "书", "画", "琴", "棋", "剑", "刀", "枪", "弓", "箭", "马", "车", "船", "舟", "桥", "路", "门", "窗", "墙", "壁", "石", "玉", "金", "银", "铜", "铁", "钢", "木", "竹", "花", "草", "树", "林", "森", "田", "地", "土", "石", "山", "峰", "岭", "谷", "洞", "穴", "井", "泉", "溪", "河", "江", "湖", "海", "洋", "天", "空", "云", "雨", "雪", "霜", "露", "雾", "风", "雷", "电", "火", "光", "明", "亮", "暗", "黑", "白", "红", "黄", "蓝", "绿", "青", "紫", "橙", "粉", "灰", "棕", "金", "银", "铜", "铁", "钢", "木", "竹", "花", "草", "树", "林", "森", "田", "地", "土", "石", "山", "峰", "岭", "谷", "洞", "穴", "井", "泉", "溪", "河", "江", "湖", "海", "洋", "月", "星", "日", "光", "辉", "耀", "灿", "煌", "瑞", "祥", "福", "禄", "寿", "康", "宁", "安", "泰", "顺", "利", "成", "功", "达", "通", "智", "慧", "聪", "敏", "捷", "迅", "速", "快", "疾", "风", "雷", "电", "火", "炎", "阳", "刚", "毅", "坚", "韧", "恒", "久", "远", "长", "高", "深", "广", "博", "大", "宏", "伟", "雄", "豪", "杰", "英", "俊", "帅", "酷", "威", "武", "勇", "猛", "烈", "强", "壮", "健", "康", "福", "禄", "寿", "喜", "乐", "欢", "笑", "歌", "舞", "诗", "书", "画", "琴", "棋", "剑", "刀", "枪", "弓", "箭", "马", "车", "船", "舟", "桥", "路", "门", "窗", "墙", "壁", "石", "玉", "金", "银", "铜", "铁", "钢", "木", "竹", "花", "草", "树", "林", "森", "田", "地", "土", "石", "山", "峰", "岭", "谷", "洞", "穴", "井", "泉", "溪", "河", "江", "湖", "海", "洋"};
        String[] femaleNames = {"芳", "娜", "敏", "静", "秀", "丽", "美", "洁", "莉", "萍", "燕", "霞", "玲", "红", "艳", "花", "草", "树", "林", "森", "田", "地", "土", "石", "山", "峰", "岭", "谷", "洞", "穴", "井", "泉", "溪", "河", "江", "湖", "海", "洋", "天", "空", "云", "雨", "雪", "霜", "露", "雾", "风", "雷", "电", "火", "光", "明", "亮", "暗", "黑", "白", "红", "黄", "蓝", "绿", "青", "紫", "橙", "粉", "灰", "棕", "金", "银", "铜", "铁", "钢", "木", "竹", "花", "草", "树", "林", "森", "田", "地", "土", "石", "山", "峰", "岭", "谷", "洞", "穴", "井", "泉", "溪", "河", "江", "湖", "海", "洋", "月", "星", "日", "光", "辉", "耀", "灿", "煌", "瑞", "祥", "福", "禄", "寿", "康", "宁", "安", "泰", "顺", "利", "成", "功", "达", "通", "智", "慧", "聪", "敏", "捷", "迅", "速", "快", "疾", "风", "雷", "电", "火", "炎", "阳", "刚", "毅", "坚", "韧", "恒", "久", "远", "长", "高", "深", "广", "博", "大", "宏", "伟", "雄", "豪", "杰", "英", "俊", "帅", "酷", "威", "武", "勇", "猛", "烈", "强", "壮", "健", "康", "福", "禄", "寿", "喜", "乐", "欢", "笑", "歌", "舞", "诗", "书", "画", "琴", "棋", "剑", "刀", "枪", "弓", "箭", "马", "车", "船", "舟", "桥", "路", "门", "窗", "墙", "壁", "石", "玉", "金", "银", "铜", "铁", "钢", "木", "竹", "花", "草", "树", "林", "森", "田", "地", "土", "石", "山", "峰", "岭", "谷", "洞", "穴", "井", "泉", "溪", "河", "江", "湖", "海", "洋", "月", "星", "日", "光", "辉", "耀", "灿", "煌", "瑞", "祥", "福", "禄", "寿", "康", "宁", "安", "泰", "顺", "利", "成", "功", "达", "通", "智", "慧", "聪", "敏", "捷", "迅", "速", "快", "疾", "风", "雷", "电", "火", "炎", "阳", "刚", "毅", "坚", "韧", "恒", "久", "远", "长", "高", "深", "广", "博", "大", "宏", "伟", "雄", "豪", "杰", "英", "俊", "帅", "酷", "威", "武", "勇", "猛", "烈", "强", "壮", "健", "康", "福", "禄", "寿", "喜", "乐", "欢", "笑", "歌", "舞", "诗", "书", "画", "琴", "棋", "剑", "刀", "枪", "弓", "箭", "马", "车", "船", "舟", "桥", "路", "门", "窗", "墙", "壁", "石", "玉", "金", "银", "铜", "铁", "钢", "木", "竹", "花", "草", "树", "林", "森", "田", "地", "土", "石", "山", "峰", "岭", "谷", "洞", "穴", "井", "泉", "溪", "河", "江", "湖", "海", "洋"};
        
        String surname = surnames[random.nextInt(surnames.length)];
        String[] namePool = random.nextBoolean() ? maleNames : femaleNames;
        
        // 增加更多变化，减少重复概率
        if (random.nextBoolean()) {
            // 单字名
            return surname + namePool[random.nextInt(namePool.length)];
        } else if (random.nextBoolean()) {
            // 双字名
            return surname + namePool[random.nextInt(namePool.length)] + namePool[random.nextInt(namePool.length)];
        } else {
            // 三字名（复姓）
            String[] compoundSurnames = {"欧阳", "司马", "上官", "东方", "南宫", "西门", "北堂", "东郭", "南郭", "西郭", "北郭", "东门", "南门", "西门", "北门", "东宫", "南宫", "西宫", "北宫", "东野", "南野", "西野", "北野", "东陵", "南陵", "西陵", "北陵", "东阳", "南阳", "西阳", "北阳", "东阴", "南阴", "西阴", "北阴", "东平", "南平", "西平", "北平", "东安", "南安", "西安", "北安", "东宁", "南宁", "西宁", "北宁", "东康", "南康", "西康", "北康", "东福", "南福", "西福", "北福", "东禄", "南禄", "西禄", "北禄", "东寿", "南寿", "西寿", "北寿", "东喜", "南喜", "西喜", "北喜", "东乐", "南乐", "西乐", "北乐", "东欢", "南欢", "西欢", "北欢", "东笑", "南笑", "西笑", "北笑", "东歌", "南歌", "西歌", "北歌", "东舞", "南舞", "西舞", "北舞", "东诗", "南诗", "西诗", "北诗", "东书", "南书", "西书", "北书", "东画", "南画", "西画", "北画", "东琴", "南琴", "西琴", "北琴", "东棋", "南棋", "西棋", "北棋", "东剑", "南剑", "西剑", "北剑", "东刀", "南刀", "西刀", "北刀", "东枪", "南枪", "西枪", "北枪", "东弓", "南弓", "西弓", "北弓", "东箭", "南箭", "西箭", "北箭", "东马", "南马", "西马", "北马", "东车", "南车", "西车", "北车", "东船", "南船", "西船", "北船", "东舟", "南舟", "西舟", "北舟", "东桥", "南桥", "西桥", "北桥", "东路", "南路", "西路", "北路", "东门", "南门", "西门", "北门", "东窗", "南窗", "西窗", "北窗", "东墙", "南墙", "西墙", "北墙", "东壁", "南壁", "西壁", "北壁", "东石", "南石", "西石", "北石", "东玉", "南玉", "西玉", "北玉", "东金", "南金", "西金", "北金", "东银", "南银", "西银", "北银", "东铜", "南铜", "西铜", "北铜", "东铁", "南铁", "西铁", "北铁", "东钢", "南钢", "西钢", "北钢", "东木", "南木", "西木", "北木", "东竹", "南竹", "西竹", "北竹", "东花", "南花", "西花", "北花", "东草", "南草", "西草", "北草", "东树", "南树", "西树", "北树", "东林", "南林", "西林", "北林", "东森", "南森", "西森", "北森", "东田", "南田", "西田", "北田", "东地", "南地", "西地", "北地", "东土", "南土", "西土", "北土", "东山", "南山", "西山", "北山", "东峰", "南峰", "西峰", "北峰", "东岭", "南岭", "西岭", "北岭", "东谷", "南谷", "西谷", "北谷", "东洞", "南洞", "西洞", "北洞", "东穴", "南穴", "西穴", "北穴", "东井", "南井", "西井", "北井", "东泉", "南泉", "西泉", "北泉", "东溪", "南溪", "西溪", "北溪", "东河", "南河", "西河", "北河", "东江", "南江", "西江", "北江", "东湖", "南湖", "西湖", "北湖", "东海", "南海", "西海", "北海", "东洋", "南洋", "西洋", "北洋", "东天", "南天", "西天", "北天", "东空", "南空", "西空", "北空", "东云", "南云", "西云", "北云", "东雨", "南雨", "西雨", "北雨", "东雪", "南雪", "西雪", "北雪", "东霜", "南霜", "西霜", "北霜", "东露", "南露", "西露", "北露", "东雾", "南雾", "西雾", "北雾", "东风", "南风", "西风", "北风", "东雷", "南雷", "西雷", "北雷", "东电", "南电", "西电", "北电", "东火", "南火", "西火", "北火", "东光", "南光", "西光", "北光", "东明", "南明", "西明", "北明", "东亮", "南亮", "西亮", "北亮", "东暗", "南暗", "西暗", "北暗", "东黑", "南黑", "西黑", "北黑", "东白", "南白", "西白", "北白", "东红", "南红", "西红", "北红", "东黄", "南黄", "西黄", "北黄", "东蓝", "南蓝", "西蓝", "北蓝", "东绿", "南绿", "西绿", "北绿", "东青", "南青", "西青", "北青", "东紫", "南紫", "西紫", "北紫", "东橙", "南橙", "西橙", "北橙", "东粉", "南粉", "西粉", "北粉", "东灰", "南灰", "西灰", "北灰", "东棕", "南棕", "西棕", "北棕"};
            String compoundSurname = compoundSurnames[random.nextInt(compoundSurnames.length)];
            return compoundSurname + namePool[random.nextInt(namePool.length)];
        }
    }

    /**
     * 定时同步数据 - 每天凌晨2点执行
     */
    @Scheduled(cron = "0 0 2 * * ?")
    public void scheduledSync() {
        System.out.println("⏰ 定时数据同步开始...");
        syncData();
    }

    /**
     * 获取数据统计信息
     */
    public String getDataStatistics() {
        long userCount = userRepository.count();
        long attendanceCount = attendanceRepository.count();
        
        return String.format("📊 数据统计:\n" +
                "用户数量: %d\n" +
                "考勤记录数量: %d\n" +
                "最后同步时间: %s", 
                userCount, attendanceCount, LocalDate.now());
    }

    /**
     * 验证数据一致性
     */
    public String validateDataConsistency() {
        StringBuilder report = new StringBuilder();
        report.append("🔍 数据一致性检查报告:\n\n");
        
        // 检查用户数据
        long userCount = userRepository.count();
        report.append("用户数据检查:\n");
        report.append("- 总用户数: ").append(userCount).append("\n");
        
        if (userCount < 3000) {
            report.append("⚠️ 用户数据不足，需要补充 ").append(3000 - userCount).append(" 条\n");
        } else {
            report.append("✅ 用户数据充足\n");
        }
        
        // 检查考勤数据
        long attendanceCount = attendanceRepository.count();
        report.append("\n考勤数据检查:\n");
        report.append("- 总考勤记录数: ").append(attendanceCount).append("\n");
        
        // 计算期望的考勤记录数（每个用户30天，排除周末）
        long expectedAttendanceCount = userCount * 22; // 大约22个工作日
        if (attendanceCount < expectedAttendanceCount * 0.8) {
            report.append("⚠️ 考勤数据不足，期望约 ").append(expectedAttendanceCount).append(" 条\n");
        } else {
            report.append("✅ 考勤数据充足\n");
        }
        
        // 检查数据重复性
        List<User> users = userRepository.findAll();
        Set<String> employeeIds = new HashSet<>();
        Set<String> usernames = new HashSet<>();
        int duplicateEmployeeIds = 0;
        int duplicateUsernames = 0;
        
        for (User user : users) {
            if (!employeeIds.add(user.getEmployeeId())) {
                duplicateEmployeeIds++;
            }
            if (!usernames.add(user.getUsername())) {
                duplicateUsernames++;
            }
        }
        
        report.append("\n数据唯一性检查:\n");
        if (duplicateEmployeeIds > 0) {
            report.append("❌ 发现 ").append(duplicateEmployeeIds).append(" 个重复的员工号\n");
        } else {
            report.append("✅ 员工号唯一性正常\n");
        }
        
        if (duplicateUsernames > 0) {
            report.append("❌ 发现 ").append(duplicateUsernames).append(" 个重复的用户名\n");
        } else {
            report.append("✅ 用户名唯一性正常\n");
        }
        
        return report.toString();
    }
}
