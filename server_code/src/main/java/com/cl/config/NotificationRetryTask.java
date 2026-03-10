package com.cl.config;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Autowired;
import com.cl.entity.JiuzhentongzhiEntity;
import com.cl.service.JiuzhentongzhiService;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import java.util.Date;
import java.util.List;
import com.cl.entity.SyslogEntity;
import com.cl.service.SyslogService;

/**
 * 通知重试定时任务
 */
@Component
public class NotificationRetryTask {

    @Autowired
    private JiuzhentongzhiService jiuzhentongzhiService;
    
    @Autowired
    private SyslogService syslogService;

    /**
     * 每5分钟执行一次，检查需要重试的通知
     */
    @Scheduled(cron = "0 0/5 * * * ?")
    public void retryFailedNotifications() {
        // 查询需要重试的通知：状态为待发送或发送失败且下次重试时间已到
        EntityWrapper<JiuzhentongzhiEntity> wrapper = new EntityWrapper<>();
        wrapper.orNew()
               .eq("zhuangtai", 0) // 0-待发送
               .orNew()
               .eq("zhuangtai", 2) // 2-发送失败
               .le("xiacishichongshijian", new Date());
        
        List<JiuzhentongzhiEntity> notifications = jiuzhentongzhiService.selectList(wrapper);
        
        for (JiuzhentongzhiEntity notification : notifications) {
            // 重新发送通知
            sendNotification(notification);
        }
    }
    
    /**
     * 发送通知
     */
    private void sendNotification(JiuzhentongzhiEntity notification) {
        // 检查是否超过最大重试次数
        int maxRetryCount = 5;
        if (notification.getFasongcishu() >= maxRetryCount) {
            // 超过最大重试次数，不再重试
            notification.setXiacishichongshijian(null);
            notification.setShibaoyuanyin(notification.getShibaoyuanyin() + "（已超过最大重试次数）");
            jiuzhentongzhiService.updateById(notification);
            saveSysLog("通知重试失败", "已超过最大重试次数", notification);
            return;
        }
        
        try {
            // 这里应该实现具体的通知发送逻辑，例如短信、邮件等
            // 为了演示，我们只是打印一条日志
            System.out.println("重试发送通知：" + notification.getTongzhibeizhu() + " 到 " + notification.getShouji());
            
            // 模拟发送失败的情况
            if (Math.random() > 0.5) {
                throw new RuntimeException("通知发送失败");
            }
            
            // 发送成功
            notification.setZhuangtai(1); // 1-已发送
            notification.setFasongcishu(notification.getFasongcishu() + 1);
            notification.setXiacishichongshijian(null);
            jiuzhentongzhiService.updateById(notification);
            
            // 记录系统日志
            saveSysLog("通知重试成功", "通知发送成功", notification);
        } catch (Exception e) {
            // 发送失败
            notification.setZhuangtai(2); // 2-发送失败
            notification.setShibaoyuanyin(e.getMessage());
            notification.setFasongcishu(notification.getFasongcishu() + 1);
            // 设置下次重试时间
            setNextRetryTime(notification);
            jiuzhentongzhiService.updateById(notification);
            
            // 记录系统日志
            saveSysLog("通知重试失败", e.getMessage(), notification);
        }
    }
    
    /**
     * 保存系统日志
     */
    private void saveSysLog(String operation, String params, JiuzhentongzhiEntity notification) {
        SyslogEntity syslog = new SyslogEntity();
        syslog.setUsername("系统");
        syslog.setOperation(operation);
        syslog.setMethod("NotificationRetryTask.sendNotification");
        syslog.setParams("通知编号: " + notification.getTongzhibianhao() + ", 接收人: " + notification.getZhanghao() + ", 手机号: " + notification.getShouji() + ", 原因: " + params);
        syslog.setTime(0L);
        syslog.setIp("127.0.0.1");
        syslog.setAddtime(new Date());
        syslogService.insert(syslog);
    }
    
    /**
     * 设置下次重试时间
     */
    private void setNextRetryTime(JiuzhentongzhiEntity notification) {
        // 最大重试次数限制
        int maxRetryCount = 5;
        int retryCount = notification.getFasongcishu();
        
        if (retryCount >= maxRetryCount) {
            // 超过最大重试次数，不再重试
            notification.setXiacishichongshijian(null);
            notification.setShibaoyuanyin(notification.getShibaoyuanyin() + "（已超过最大重试次数）");
            return;
        }
        
        java.util.Calendar calendar = java.util.Calendar.getInstance();
        // 简单的重试策略：每次重试间隔递增
        int delayMinutes = (int) Math.pow(2, retryCount) * 5; // 5分钟，10分钟，20分钟...
        calendar.add(java.util.Calendar.MINUTE, delayMinutes);
        notification.setXiacishichongshijian(calendar.getTime());
    }
}
