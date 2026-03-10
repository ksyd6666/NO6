-- 更新菜单配置，添加通知记录管理菜单
-- 执行此脚本前请备份数据库

-- 查询当前菜单配置
-- SELECT * FROM menu WHERE id = 1;

-- 直接更新菜单JSON，添加通知记录管理菜单
-- 注意：此操作会覆盖原有菜单配置，请确保已备份

UPDATE menu 
SET menujson = '[
  {
    "backMenu": [
      {
        "child": [
          {
            "allButtons": ["新增", "查看", "修改", "删除"],
            "appFrontIcon": "cuIcon-send",
            "buttons": ["新增", "查看", "修改", "删除"],
            "classname": "users",
            "menu": "管理员",
            "menuJump": "列表",
            "tableName": "users"
          },
          {
            "allButtons": ["新增", "查看", "修改", "删除", "私信"],
            "appFrontIcon": "cuIcon-pic",
            "buttons": ["新增", "查看", "修改", "删除"],
            "classname": "yonghu",
            "menu": "用户",
            "menuJump": "列表",
            "tableName": "yonghu"
          },
          {
            "allButtons": ["新增", "查看", "修改", "删除", "私信", "预约"],
            "appFrontIcon": "cuIcon-addressbook",
            "buttons": ["新增", "查看", "修改", "删除"],
            "classname": "yisheng",
            "menu": "医生",
            "menuJump": "列表",
            "tableName": "yisheng"
          }
        ],
        "fontClass": "icon-user7",
        "menu": "用户管理",
        "unicode": "&#xef9d;"
      },
      {
        "child": [
          {
            "allButtons": ["新增", "查看", "修改", "删除", "药品库存统计", "首页总数", "首页统计", "入库", "出库"],
            "appFrontIcon": "cuIcon-qrcode",
            "buttons": ["新增", "查看", "修改", "删除", "药品库存统计", "首页总数", "首页统计", "入库", "出库"],
            "classname": "yaopinxinxi",
            "menu": "药品信息",
            "menuJump": "列表",
            "tableName": "yaopinxinxi"
          }
        ],
        "fontClass": "icon-common47",
        "menu": "药品信息管理",
        "unicode": "&#xef63;"
      },
      {
        "child": [
          {
            "allButtons": ["新增", "查看", "修改", "删除"],
            "appFrontIcon": "cuIcon-circle",
            "buttons": ["查看", "修改", "删除"],
            "classname": "rukujilu",
            "menu": "入库记录",
            "menuJump": "列表",
            "tableName": "rukujilu"
          }
        ],
        "fontClass": "icon-common44",
        "menu": "入库记录管理",
        "unicode": "&#xef28;"
      },
      {
        "child": [
          {
            "allButtons": ["新增", "查看", "修改", "删除"],
            "appFrontIcon": "cuIcon-attentionfavor",
            "buttons": ["查看", "修改", "删除"],
            "classname": "chukujilu",
            "menu": "出库记录",
            "menuJump": "列表",
            "tableName": "chukujilu"
          }
        ],
        "fontClass": "icon-common1",
        "menu": "出库记录管理",
        "unicode": "&#xeda3;"
      },
      {
        "child": [
          {
            "allButtons": ["新增", "查看", "修改", "删除", "审核", "医生预约统计", "首页总数", "首页统计", "通知"],
            "appFrontIcon": "cuIcon-flashlightopen",
            "buttons": ["查看", "修改", "删除", "医生预约统计", "首页总数", "首页统计", "通知"],
            "classname": "yishengyuyue",
            "menu": "医生预约",
            "menuJump": "列表",
            "tableName": "yishengyuyue"
          }
        ],
        "fontClass": "icon-common31",
        "menu": "医生预约管理",
        "unicode": "&#xee4b;"
      },
      {
        "child": [
          {
            "allButtons": ["新增", "查看", "修改", "删除", "签到"],
            "appFrontIcon": "cuIcon-edit",
            "buttons": ["查看", "修改", "删除", "签到"],
            "classname": "jiuzhentongzhi",
            "menu": "就诊通知",
            "menuJump": "列表",
            "tableName": "jiuzhentongzhi"
          }
        ],
        "fontClass": "icon-common5",
        "menu": "就诊通知管理",
        "unicode": "&#xeda7;"
      },
      {
        "child": [
          {
            "allButtons": ["查看", "删除", "重试"],
            "appFrontIcon": "cuIcon-notice",
            "buttons": ["查看", "删除", "重试"],
            "classname": "tongzhijilu",
            "menu": "通知记录",
            "menuJump": "列表",
            "tableName": "tongzhijilu"
          }
        ],
        "fontClass": "icon-common11",
        "menu": "通知记录管理",
        "unicode": "&#xedaa;"
      },
      {
        "child": [
          {
            "allButtons": ["新增", "查看", "修改", "删除"],
            "appFrontIcon": "cuIcon-cardboardfill",
            "buttons": ["新增", "查看", "修改", "删除"],
            "classname": "jiuzhenqiandao",
            "menu": "就诊签到",
            "menuJump": "列表",
            "tableName": "jiuzhenqiandao"
          }
        ],
        "fontClass": "icon-common28",
        "menu": "就诊签到管理",
        "unicode": "&#xee42;"
      },
      {
        "child": [
          {
            "allButtons": ["新增", "查看", "修改", "删除"],
            "appFrontIcon": "cuIcon-pic",
            "buttons": ["新增", "查看", "修改", "删除"],
            "classname": "zhenduanbingli",
            "menu": "诊断病历",
            "menuJump": "列表",
            "tableName": "zhenduanbingli"
          }
        ],
        "fontClass": "icon-common35",
        "menu": "诊断病历管理",
        "unicode": "&#xee4f;"
      },
      {
        "child": [
          {
            "allButtons": ["新增", "查看", "修改", "删除"],
            "appFrontIcon": "cuIcon-medal",
            "buttons": ["新增", "查看", "修改", "删除"],
            "classname": "chufangxinxi",
            "menu": "处方信息",
            "menuJump": "列表",
            "tableName": "chufangxinxi"
          }
        ],
        "fontClass": "icon-common12",
        "menu": "处方信息管理",
        "unicode": "&#xedab;"
      },
      {
        "child": [
          {
            "allButtons": ["新增", "查看", "修改", "删除"],
            "appFrontIcon": "cuIcon-time",
            "buttons": ["新增", "查看", "修改", "删除"],
            "classname": "paibanxinxi",
            "menu": "排班信息",
            "menuJump": "列表",
            "tableName": "paibanxinxi"
          }
        ],
        "fontClass": "icon-common2",
        "menu": "排班信息管理",
        "unicode": "&#xeda4;"
      },
      {
        "child": [
          {
            "allButtons": ["新增", "查看", "修改", "删除"],
            "appFrontIcon": "cuIcon-message",
            "buttons": ["查看", "修改", "删除"],
            "classname": "messages",
            "menu": "反馈建议",
            "menuJump": "列表",
            "tableName": "messages"
          }
        ],
        "fontClass": "icon-common29",
        "menu": "反馈建议管理",
        "unicode": "&#xee43;"
      },
      {
        "child": [
          {
            "allButtons": ["新增", "查看", "修改", "删除"],
            "appFrontIcon": "cuIcon-link",
            "buttons": ["新增", "查看", "修改", "删除"],
            "classname": "friendshipLink",
            "menu": "友情链接",
            "menuJump": "列表",
            "tableName": "friendship_link"
          }
        ],
        "fontClass": "icon-common9",
        "menu": "友情链接管理",
        "unicode": "&#xeda8;"
      },
      {
        "child": [
          {
            "allButtons": ["新增", "查看", "修改", "删除"],
            "appFrontIcon": "cuIcon-news",
            "buttons": ["新增", "查看", "修改", "删除"],
            "classname": "news",
            "menu": "健康知识",
            "menuJump": "列表",
            "tableName": "news"
          }
        ],
        "fontClass": "icon-common25",
        "menu": "健康知识管理",
        "unicode": "&#xee3f;"
      },
      {
        "child": [
          {
            "allButtons": ["新增", "查看", "修改", "删除"],
            "appFrontIcon": "cuIcon-pic",
            "buttons": ["新增", "查看", "修改", "删除"],
            "classname": "config",
            "menu": "轮播图",
            "menuJump": "列表",
            "tableName": "config"
          }
        ],
        "fontClass": "icon-common33",
        "menu": "轮播图管理",
        "unicode": "&#xee4d;"
      },
      {
        "child": [
          {
            "allButtons": ["查看", "删除"],
            "appFrontIcon": "cuIcon-form",
            "buttons": ["查看", "删除"],
            "classname": "syslog",
            "menu": "操作日志",
            "menuJump": "列表",
            "tableName": "syslog"
          }
        ],
        "fontClass": "icon-common6",
        "menu": "系统管理",
        "unicode": "&#xeda5;"
      }
    ],
    "frontMenu": [
      {
        "child": [
          {
            "allButtons": ["查看", "预约"],
            "appFrontIcon": "cuIcon-addressbook",
            "buttons": ["查看", "预约"],
            "classname": "yisheng",
            "menu": "医生列表",
            "menuJump": "列表",
            "tableName": "yisheng"
          }
        ],
        "fontClass": "icon-common14",
        "menu": "医生",
        "unicode": "&#xedad;"
      },
      {
        "child": [
          {
            "allButtons": ["查看"],
            "appFrontIcon": "cuIcon-news",
            "buttons": ["查看"],
            "classname": "news",
            "menu": "健康知识列表",
            "menuJump": "列表",
            "tableName": "news"
          }
        ],
        "fontClass": "icon-common25",
        "menu": "健康知识",
        "unicode": "&#xee3f;"
      }
    ]
  }
]'
WHERE id = 1;

-- 验证更新结果
SELECT * FROM menu WHERE id = 1;
