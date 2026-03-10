package com.cl.service.impl;

import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;
import java.util.Map;
import java.util.List;
import java.util.Date;
import java.util.Calendar;

import com.baomidou.mybatisplus.mapper.Wrapper;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.cl.utils.PageUtils;
import com.cl.utils.Query;
import com.cl.utils.CommonUtil;

import com.cl.dao.YishengyuyueDao;
import com.cl.entity.YishengyuyueEntity;
import com.cl.service.YishengyuyueService;
import com.cl.entity.view.YishengyuyueView;
import com.cl.entity.JiuzhentongzhiEntity;
import com.cl.service.JiuzhentongzhiService;
import com.cl.entity.SyslogEntity;
import com.cl.service.SyslogService;

@Service("yishengyuyueService")
public class YishengyuyueServiceImpl extends ServiceImpl<YishengyuyueDao, YishengyuyueEntity> implements YishengyuyueService {

    @Autowired
    private JiuzhentongzhiService jiuzhentongzhiService;
    
    @Autowired
    private SyslogService syslogService;

     
    @Override
    public PageUtils queryPage(Map<String, Object> params) {
        Page<YishengyuyueEntity> page = this.selectPage(
                new Query<YishengyuyueEntity>(params).getPage(),
                new EntityWrapper<YishengyuyueEntity>()
        );
        return new PageUtils(page);
    }
    
    @Override
	public PageUtils queryPage(Map<String, Object> params, Wrapper<YishengyuyueEntity> wrapper) {
	  Page<YishengyuyueView> page =new Query<YishengyuyueView>(params).getPage();
        page.setRecords(baseMapper.selectListView(page,wrapper));
     	PageUtils pageUtil = new PageUtils(page);
     	return pageUtil;
  	}
    
	@Override
	public List<YishengyuyueView> selectListView(Wrapper<YishengyuyueEntity> wrapper) {
		return baseMapper.selectListView(wrapper);
	}

	@Override
	public YishengyuyueView selectView(Wrapper<YishengyuyueEntity> wrapper) {
		return baseMapper.selectView(wrapper);
	}
	
    /**
     * 审核通过后创建通知
     */
    public void createNotificationsAfterApproval(YishengyuyueEntity yishengyuyue) {
        createAllNotifications(yishengyuyue);
    }
    
    /**
     * 创建所有后续提醒
     */
    private void createAllNotifications(YishengyuyueEntity yishengyuyue) {
        // 1. 预约成功通知
        createNotification(yishengyuyue, "预约成功", "您的预约已成功提交并通过审核");
        
        // 2. 审核通过通知
        createNotification(yishengyuyue, "审核通过", "您的预约已审核通过，请准时就诊");
        
        // 3. 就诊前一天提醒
        createNotificationWithDelay(yishengyuyue, "就诊提醒", "您明天有预约，请准时前往医院就诊", 1);
        
        // 4. 就诊当天提醒
        createNotificationWithDelay(yishengyuyue, "就诊提醒", "您今天有预约，请准时前往医院就诊", 0);
    }
    
    /**
     * 创建通知
     */
    private void createNotification(YishengyuyueEntity yishengyuyue, String title, String content) {
        JiuzhentongzhiEntity notification = new JiuzhentongzhiEntity();
        notification.setTongzhibianhao(CommonUtil.getRandomString(10));
        notification.setYishengzhanghao(yishengyuyue.getYishengzhanghao());
        notification.setDianhua(yishengyuyue.getDianhua());
        notification.setJiuzhenshijian(yishengyuyue.getYuyueshijian());
        notification.setTongzhishijian(new Date());
        notification.setZhanghao(yishengyuyue.getZhanghao());
        notification.setShouji(yishengyuyue.getShouji());
        notification.setTongzhibeizhu(title + ": " + content);
        notification.setZhuangtai(0); // 0-待发送
        notification.setFasongcishu(0);
        
        // 保存通知
        jiuzhentongzhiService.insert(notification);
        
        // 尝试发送通知
        sendNotification(notification);
    }
    
    /**
     * 创建延迟通知
     */
    private void createNotificationWithDelay(YishengyuyueEntity yishengyuyue, String title, String content, int daysBefore) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(yishengyuyue.getYuyueshijian());
        calendar.add(Calendar.DAY_OF_MONTH, -daysBefore);
        
        JiuzhentongzhiEntity notification = new JiuzhentongzhiEntity();
        notification.setTongzhibianhao(CommonUtil.getRandomString(10));
        notification.setYishengzhanghao(yishengyuyue.getYishengzhanghao());
        notification.setDianhua(yishengyuyue.getDianhua());
        notification.setJiuzhenshijian(yishengyuyue.getYuyueshijian());
        notification.setTongzhishijian(calendar.getTime());
        notification.setZhanghao(yishengyuyue.getZhanghao());
        notification.setShouji(yishengyuyue.getShouji());
        notification.setTongzhibeizhu(title + ": " + content);
        notification.setZhuangtai(0); // 0-待发送
        notification.setFasongcishu(0);
        
        // 保存通知
        jiuzhentongzhiService.insert(notification);
        
        // 尝试发送通知
        sendNotification(notification);
    }
    
    /**
     * 发送通知
     */
    private void sendNotification(JiuzhentongzhiEntity notification) {
        try {
            // 检查用户接收状态
            if (!checkUserReceiveStatus(notification)) {
                notification.setZhuangtai(2); // 2-发送失败
                notification.setShibaoyuanyin("用户接收状态异常");
                notification.setFasongcishu(notification.getFasongcishu() + 1);
                // 设置下次重试时间
                setNextRetryTime(notification);
                jiuzhentongzhiService.updateById(notification);
                
                // 记录系统日志
                saveSysLog("通知发送失败", "用户接收状态异常", notification);
                return;
            }
            
            // 这里应该实现具体的通知发送逻辑，例如短信、邮件等
            // 为了演示，我们只是打印一条日志
            System.out.println("发送通知：" + notification.getTongzhibeizhu() + " 到 " + notification.getShouji());
            
            // 模拟发送失败的情况
            if (Math.random() > 0.5) {
                throw new RuntimeException("通知发送失败");
            }
            
            // 发送成功
            notification.setZhuangtai(1); // 1-已发送
            notification.setFasongcishu(notification.getFasongcishu() + 1);
            jiuzhentongzhiService.updateById(notification);
        } catch (Exception e) {
            // 发送失败
            notification.setZhuangtai(2); // 2-发送失败
            notification.setShibaoyuanyin(e.getMessage());
            notification.setFasongcishu(notification.getFasongcishu() + 1);
            // 设置下次重试时间
            setNextRetryTime(notification);
            jiuzhentongzhiService.updateById(notification);
            
            // 记录系统日志
            saveSysLog("通知发送失败", e.getMessage(), notification);
        }
    }
    
    /**
     * 保存系统日志
     */
    private void saveSysLog(String operation, String params, JiuzhentongzhiEntity notification) {
        SyslogEntity syslog = new SyslogEntity();
        syslog.setUsername("系统");
        syslog.setOperation(operation);
        syslog.setMethod("YishengyuyueServiceImpl.sendNotification");
        syslog.setParams("通知编号: " + notification.getTongzhibianhao() + ", 接收人: " + notification.getZhanghao() + ", 手机号: " + notification.getShouji() + ", 失败原因: " + params);
        syslog.setTime(0L);
        syslog.setIp("127.0.0.1");
        syslog.setAddtime(new Date());
        syslogService.insert(syslog);
    }
    
    /**
     * 检查用户接收状态
     */
    private boolean checkUserReceiveStatus(JiuzhentongzhiEntity notification) {
        // 检查用户是否存在
        if (notification.getZhanghao() == null || notification.getZhanghao().isEmpty()) {
            return false;
        }
        
        // 检查手机号是否有效
        if (notification.getShouji() == null || notification.getShouji().isEmpty()) {
            return false;
        }
        
        // 检查手机号格式是否正确（简单的11位数字检查）
        if (!notification.getShouji().matches("^1[3-9]\\d{9}$")) {
            return false;
        }
        
        // 检查通知时间是否有效
        if (notification.getTongzhishijian() == null) {
            return false;
        }
        
        // 检查就诊时间是否有效
        if (notification.getJiuzhenshijian() == null) {
            return false;
        }
        
        // 这里可以添加更多的检查逻辑，例如：
        // 1. 检查用户是否启用了通知
        // 2. 检查用户是否在黑名单中
        // 3. 检查用户的通知偏好设置
        
        return true;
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
        
        Calendar calendar = Calendar.getInstance();
        // 简单的重试策略：每次重试间隔递增
        int delayMinutes = (int) Math.pow(2, retryCount) * 5; // 5分钟，10分钟，20分钟...
        calendar.add(Calendar.MINUTE, delayMinutes);
        notification.setXiacishichongshijian(calendar.getTime());
    }

    @Override
    public List<Map<String, Object>> selectValue(Map<String, Object> params, Wrapper<YishengyuyueEntity> wrapper) {
        return baseMapper.selectValue(params, wrapper);
    }

    @Override
    public List<Map<String, Object>> selectTimeStatValue(Map<String, Object> params, Wrapper<YishengyuyueEntity> wrapper) {
        return baseMapper.selectTimeStatValue(params, wrapper);
    }

    @Override
    public List<Map<String, Object>> selectGroup(Map<String, Object> params, Wrapper<YishengyuyueEntity> wrapper) {
        return baseMapper.selectGroup(params, wrapper);
    }




}
