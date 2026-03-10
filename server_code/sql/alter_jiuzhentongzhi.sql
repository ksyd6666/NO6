-- 为 jiuzhentongzhi 表添加新字段
ALTER TABLE jiuzhentongzhi ADD COLUMN zhuangtai INT DEFAULT 0 COMMENT '通知状态：0-待发送，1-已发送，2-发送失败，3-已读';
ALTER TABLE jiuzhentongzhi ADD COLUMN fasongcishu INT DEFAULT 0 COMMENT '发送次数';
ALTER TABLE jiuzhentongzhi ADD COLUMN shibaoyuanyin VARCHAR(255) COMMENT '失败原因';
ALTER TABLE jiuzhentongzhi ADD COLUMN xiacishichongshijian DATETIME COMMENT '下次重试时间';
