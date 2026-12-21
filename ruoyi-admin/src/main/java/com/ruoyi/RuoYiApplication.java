package com.ruoyi;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.stream.Stream;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration;

/**
 * 启动程序
 * 
 * @author ruoyi
 */
@SpringBootApplication(exclude = { DataSourceAutoConfiguration.class })
public class RuoYiApplication
{
    public static void main(String[] args)
    {
        // System.setProperty("spring.devtools.restart.enabled", "false");
        // IDEA 重新编译时可能只复制 class 而不复制 resources，这里兜底从源码目录加载配置
        System.setProperty("spring.config.additional-location",
                "optional:file:./ruoyi-admin/src/main/resources/,optional:file:./src/main/resources/");
        // 再把各模块 resources 同步回 target/classes，避免 MyBatis 等按 classpath 读取时找不到文件
        syncTargetResources();
        SpringApplication.run(RuoYiApplication.class, args);
        System.out.println("(♥◠‿◠)ﾉﾞ  若依启动成功   ლ(´ڡ`ლ)ﾞ  \n" +
                " .-------.       ____     __        \n" +
                " |  _ _   \\      \\   \\   /  /    \n" +
                " | ( ' )  |       \\  _. /  '       \n" +
                " |(_ o _) /        _( )_ .'         \n" +
                " | (_,_).' __  ___(_ o _)'          \n" +
                " |  |\\ \\  |  ||   |(_,_)'         \n" +
                " |  | \\ `'   /|   `-'  /           \n" +
                " |  |  \\    /  \\      /           \n" +
                " ''-'   `'-'    `-..-'              ");
    }

    /**
     * IDEA 增量编译时可能清空 target/classes 下的非 class 资源，
     * 导致 application.yml、mybatis/mybatis-config.xml、mapper/*.xml 等按 classpath 读取时缺失。
     * 启动前把源码目录中的资源同步回目标目录，保证运行配置完整。
     */
    private static void syncTargetResources()
    {
        Path base = Paths.get(System.getProperty("user.dir"));
        try (Stream<Path> modules = Files.list(base))
        {
            List<Path> moduleDirs = modules.filter(Files::isDirectory).toList();
            for (Path module : moduleDirs)
            {
                Path src = module.resolve("src/main/resources");
                Path dest = module.resolve("target/classes");
                if (!Files.isDirectory(src) || !Files.isDirectory(dest))
                {
                    continue;
                }
                try (Stream<Path> files = Files.walk(src))
                {
                    for (Path file : files.filter(Files::isRegularFile).toList())
                    {
                        Path relative = src.relativize(file);
                        Path target = dest.resolve(relative.toString());
                        Files.createDirectories(target.getParent());
                        Files.copy(file, target, StandardCopyOption.REPLACE_EXISTING);
                    }
                }
                catch (IOException e)
                {
                    // 单个模块同步失败不影响启动，运行环境可能不含源码目录
                }
            }
        }
        catch (IOException e)
        {
            // 忽略：部分部署环境工作目录下没有源码
        }
    }
}
