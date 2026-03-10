package com.cl.service.impl;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.cl.entity.TongzhijiluEntity;
import com.cl.service.TongzhijiluService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * 通知定时任务服务
 * 用于定时发送预约提醒通知
 */
@Component
public class NotificationScheduledService {

    @Autowired
    private TongzhijiluService tongzhijiluService;

    /**
     * 每分钟检查一次，发送就诊前一天提醒
     * 每天上午9点发送第二天的就诊提醒
     */
    @Scheduled(cron = "0 0 9 * * ?")
    public void sendOneDayBeforeNotification() {
        // 计算明天的时间范围
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_YEAR, 1);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        Date tomorrowStart = cal.getTime();
        
        cal.set(Calendar.HOUR_OF_DAY, 23);
        cal.set(Calendar.MINUTE, 59);
        cal.set(Calendar.SECOND, 59);
        Date tomorrowEnd = cal.getTime();
        
        // 查询明天就诊的待发送通知（就诊前一天提醒）
        EntityWrapper<TongzhijiluEntity> ew = new EntityWrapper<>();
        ew.eq("tongzhileixing", 2); // 就诊前一天提醒
        ew.eq("fasongzhuangtai", 0); // 待发送
        ew.between("jiuzhenshijian", tomorrowStart, tomorrowEnd);
        
        List<TongzhijiluEntity> list = tongzhijiluService.selectList(ew);
        
        for (TongzhijiluEntity tongzhijilu : list) {
            sendNotification(tongzhijilu);
        }
        
        System.out.println("【定时任务】就诊前一天提醒发送完成，共处理 " + list.size() + " 条通知");
    }
    
    /**
     * 每天早上7点发送当天就诊提醒
     */
    @Scheduled(cron = "0 0 7 * * ?")
    public void sendSameDayNotification() {
        // 计算今天的时间范围
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        Date todayStart = cal.getTime();
        
        cal.set(Calendar.HOUR_OF_DAY, 23);
        cal.set(Calendar.MINUTE, 59);
        cal.set(Calendar.SECOND, 59);
        Date todayEnd = cal.getTime();
        
        // 查询今天就诊的待发送通知（就诊当天提醒）
        EntityWrapper<TongzhijiluEntity> ew = new EntityWrapper<>();
        ew.eq("tongzhileixing", 3); // 就诊当天提醒
        ew.eq("fasongzhuangtai", 0); // 待发送
        ew.between("jiuzhenshijian", todayStart, todayEnd);
        
        List<TongzhijiluEntity> list = tongzhijiluService.selectList(ew);
        
        for (TongzhijiluEntity tongzhijilu : list) {
            sendNotification(tongzhijilu);
        }
        
        System.out.println("【定时任务】就诊当天提醒发送完成，共处理 " + list.size() + " 条通知");
    }
    
    /**
     * 每5分钟检查一次发送失败的通知，自动重试（最多重试3次）
     */
    @Scheduled(cron = "0 0/5 * * * ?")
    public void retryFailedNotifications() {
        EntityWrapper<TongzhijiluEntity> ew = new EntityWrapper<>();
        ew.eq("fasongzhuangtai", 2); // 发送失败
        ew.lt("chongshicishu", 3); // 重试次数小于3次
        
        List<TongzhijiluEntity> list = tongzhijiluService.selectList(ew);
        
        for (TongzhijiluEntity tongzhijilu : list) {
            sendNotification(tongzhijilu);
        }
        
        if (!list.isEmpty()) {
            System.out.println("【定时任务】失败通知自动重试完成，共处理 " + list.size() + " 条通知");
        }
    }
    
    /**
     * 发送通知
     */
    private void sendNotification(TongzhijiluEntity tongzhijilu) {
        boolean sendSuccess = doSendNotification(tongzhijilu);
        
        if (sendSuccess) {
            tongzhijilu.setFasongzhuangtai(1); // 发送成功
            tongzhijilu.setFasongshijian(new Date());
            tongzhijilu.setShibaiyuanyin(null);
        } else {
            tongzhijilu.setFasongzhuangtai(2); // 发送失败
            tongzhijilu.setChongshicishu(tongzhijilu.getChongshicishu() + 1);
            tongzhijilu.setShibaiyuanyin("发送失败，请检查用户联系方式");
        }
        
        tongzhijiluService.updateById(tongzhijilu);
    }
    
    /**
     * 执行发送通知（模拟）
     * 实际项目中这里可以调用短信接口、邮件接口或推送服务
     */
    private boolean doSendNotification(TongzhijiluEntity tongzhijilu) {
        // 模拟发送，90%成功率
        // 实际项目中应该调用真实的通知服务
        // 例如：短信服务、邮件服务、APP推送等
        
        String typeName = "";
        switch (tongzhijilu.getTongzhileixing()) {
            case 1:
                typeName = "预约成功通知";
                break;
            case 2:
                typeName = "就诊前一天提醒";
                break;
            case 3:
                typeName = "就诊当天提醒";
                break;
        }
        
        System.out.println("【发送通知】类型：" + typeName + 
                "，用户：" + tongzhijilu.getZhanghao() + 
                "，内容：" + tongzhijilu.getTongzhineirong());
        
        return Math.random() > 0.1; // 90%成功率
    }
}
