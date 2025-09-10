package com.example.useradmin.util;

import com.example.useradmin.entity.User;
import com.example.useradmin.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.Random;
import java.util.HashSet;
import java.util.Set;

@Component
public class DataGenerator implements CommandLineRunner {

    private final UserRepository userRepository;

    public DataGenerator(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // 生成员工号 - 根据部门和序号生成
    private String generateEmployeeId(int index, String department) {
        String deptCode;
        switch (department) {
            case "开发部": deptCode = "RD"; break;
            case "市场部": deptCode = "MK"; break;
            case "人事部": deptCode = "HR"; break;
            case "财务部": deptCode = "FN"; break;
            case "运营部": deptCode = "OP"; break;
            default: deptCode = "EMP"; break;
        }

        int currentYear = LocalDate.now().getYear();
        String sequence = String.format("%04d", index);
        return deptCode + currentYear + sequence;
    }

    // 生成真实的中文姓名
    private String generateChineseName() {
        String[] surnames = {"王", "李", "张", "刘", "陈", "杨", "黄", "赵", "吴", "周", "徐", "孙", "马", "朱", "胡", "郭", "何", "林", "罗", "高"};
        String[] maleNames = {"伟", "强", "磊", "军", "勇", "涛", "明", "超", "亮", "华", "建", "文", "杰", "峰", "辉"};
        String[] femaleNames = {"芳", "娜", "敏", "静", "秀", "丽", "美", "洁", "莉", "萍", "燕", "霞", "玲", "红", "艳"};

        Random random = new Random();
        String surname = surnames[random.nextInt(surnames.length)];
        String[] namePool = random.nextBoolean() ? maleNames : femaleNames;

        if (random.nextBoolean()) {
            // 单字名
            return surname + namePool[random.nextInt(namePool.length)];
        } else {
            // 双字名
            return surname + namePool[random.nextInt(namePool.length)] + namePool[random.nextInt(namePool.length)];
        }
    }

    @Override
    public void run(String... args) {
        // 检查是否已有数据，避免重复生成
        if (userRepository.count() > 0) {
            System.out.println("📊 数据库中已存在用户数据，跳过数据生成。");
            return;
        }

        String[] departments = {"开发部", "市场部", "人事部", "财务部", "运营部"};
        String[] roles = {"管理员", "普通用户"};
        String[] provinces = {"北京", "上海", "广州", "深圳", "杭州", "成都", "武汉", "南京"};
        Random random = new Random();
        Set<String> usedEmployeeIds = new HashSet<>();
        Set<String> usedUsernames = new HashSet<>();

        for (int i = 1; i <= 3000; i++) {
            User user = new User();

            // 生成唯一的员工号
            String department = departments[random.nextInt(departments.length)];
            String employeeId;
            do {
                employeeId = generateEmployeeId(i, department);
            } while (usedEmployeeIds.contains(employeeId));
            usedEmployeeIds.add(employeeId);

            // 生成唯一的用户名
            String username;
            do {
                username = generateChineseName();
            } while (usedUsernames.contains(username));
            usedUsernames.add(username);

            user.setEmployeeId(employeeId);
            user.setUsername(username);
            user.setPassword("123456"); // 实际应用中应加密
            user.setRole(roles[random.nextInt(roles.length)]);
            user.setDepartment(department);
            user.setLink("138" + String.format("%08d", 10000000 + random.nextInt(89999999)));
            user.setAddress(provinces[random.nextInt(provinces.length)]);

            // 生成合理的年龄和生日
            int age = 22 + (int)(random.nextGaussian() * 8 + 8); // 平均30岁，标准差8
            age = Math.max(22, Math.min(60, age)); // 限制在22-60岁

            LocalDate currentDate = LocalDate.now();
            LocalDate birthday = currentDate.minusYears(age)
                    .minusDays(random.nextInt(365));
            user.setBirthday(birthday);
            user.setAge(age);

            try {
                userRepository.save(user);
                if (i % 500 == 0) {
                    System.out.println("📝 已生成 " + i + " 条用户数据...");
                }
            } catch (Exception e) {
                System.err.println("❌ 保存用户数据失败 (ID: " + i + "): " + e.getMessage());
            }
        }

        System.out.println("🌟 3000 条模拟用户数据生成完毕！");
    }
}