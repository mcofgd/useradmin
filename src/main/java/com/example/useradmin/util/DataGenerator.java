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
            System.out.println("💡 如需重新生成数据，请使用数据同步API: POST /api/sync/trigger");
            return;
        }

        // 与前端一致的8个部门
        String[] departments = {"研发部", "市场部", "人事部", "财务部", "运营部", "产品部", "设计部", "客服部"};
        String[] roles = {"管理员", "普通用户"};
        // 省级名称，便于与 ECharts 中国地图匹配
        String[] provinces = {"河北", "山西", "辽宁", "吉林", "黑龙江", "江苏", "浙江", "安徽", "福建", "江西", "山东", "河南", "湖北", "湖南", "广东", "海南", "四川", "贵州", "云南", "陕西", "甘肃", "青海", "台湾", "内蒙古", "广西", "西藏", "宁夏", "新疆", "北京", "天津", "上海", "重庆", "香港", "澳门"};
        Random random = new Random();
        Set<String> usedEmployeeIds = new HashSet<>();
        Set<String> usedUsernames = new HashSet<>();

        for (int i = 1; i <= 3000; i++) {
            User user = new User();

            // 生成唯一的员工号
            String department = pickWeightedDepartment(random);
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

    // 按权重选择部门（与前端保持一致）
    private String pickWeightedDepartment(Random random) {
        int r = random.nextInt(10000);
        int acc = 0;
        acc += 2800; if (r < acc) return "研发部";     // 28%
        acc += 1500; if (r < acc) return "市场部";     // 15%
        acc += 600;  if (r < acc) return "人事部";     // 6%
        acc += 800;  if (r < acc) return "财务部";     // 8%
        acc += 1200; if (r < acc) return "运营部";     // 12%
        acc += 1500; if (r < acc) return "产品部";     // 15%
        acc += 1000; if (r < acc) return "设计部";     // 10%
        return "客服部";                              // 6%
    }
}