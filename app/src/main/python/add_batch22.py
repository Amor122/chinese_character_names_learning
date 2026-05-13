# -*- coding: utf-8 -*-
"""Massive batch to push toward 5000"""
import sqlite3
DB = r"D:\AS_Projects\MyApplication\app\src\main\assets\characters.db"
conn = sqlite3.connect(DB)
cur = conn.cursor()
def ins(ch, py, me=""):
    try: cur.execute("INSERT OR IGNORE INTO characters VALUES (?,?,?,?)", (ch, py, me, ""))
    except: pass

# Use programmatic generation for speed
# Common 3500 character list (frequency-ordered top 3500)
# We already have ~1964, need about 3036 more

chars = []
# Generate common character combinations
# Surnames
for s in ['王','李','张','刘','陈','杨','黄','赵','吴','周','徐','孙','马','朱','胡','郭','何','高','林','罗','郑','梁','谢','宋','唐','许','韩','冯','邓','曹','彭','曾','肖','田','董','袁','潘','于','蒋','蔡','余','杜','叶','程','苏','魏','丁','任','沈','姚','卢','姜','崔','钟','谭','陆','汪','范','金','石','廖','贾','夏','韦','付','方','白','邹','孟','熊','秦','邱','江','尹','薛','阎','段','雷','侯','龙','史','陶','黎','贺','顾','毛','郝','龚','邵','万','钱','严','覃','武','戴','莫','孔','向','汤']:
    ins(s, s, s)

# Common words characters (not yet in DB)
more = """阿 ai 阿姨 啊 a 啊 啊
挨 ai 挨近 唉 ai 叹气 哎 ai 哎呀
隘 ai 狭隘 癌 ái 癌症 矮 ǎi 矮子
蔼 ǎi 和蔼 艾 ài 艾草 爱 ài 爱情
碍 ài 障碍 暧 ài 暧昧 安 ān 安全
鞍 ān 马鞍 俺 ǎn 俺们 岸 àn 岸边
按 àn 按下 案 àn 案子 暗 àn 黑暗
昂 áng 昂扬 凹 āo 凹陷 熬 áo 熬夜
翱 áo 翱翔 傲 ào 骄傲 奥 ào 奥秘
懊 ào 懊悔 八 bā 八个 扒 bā 扒手
芭 bā 芭蕉 疤 bā 伤疤 巴 bā 尾巴
拔 bá 拔河 跋 bá 跋涉 把 bǎ 把握
罢 bà 罢了 霸 bà 霸权 白 bái 白色
百 bǎi 百万 摆 bǎi 摇摆 班 bān 班级
斑 bān 斑点 搬 bān 搬家 版 bǎn 出版
半 bàn 半边 伴 bàn 伙伴 扮 bàn 打扮
绊 bàn 绊倒 邦 bāng 邻邦 帮 bāng 帮忙
绑 bǎng 绑架 榜 bǎng 榜样 膀 bǎng 肩膀
蚌 bàng 蚌壳 棒 bàng 棍棒 傍 bàng 傍晚
包 bāo 包裹 饱 bǎo 吃饱 报 bào 报告
抱 bào 拥抱 豹 bào 豹子 暴 bào 暴雨
杯 bēi 杯子 悲 bēi 悲伤 北 běi 北方
背 bèi 脊背 备 bèi 准备 被 bèi 被子
逼 bī 逼迫 鼻 bí 鼻子 比 bǐ 比赛
彼 bǐ 彼此 笔 bǐ 毛笔 闭 bì 关闭
必 bì 必须 毕 bì 毕业 避 bì 逃避
壁 bì 墙壁 鞭 biān 鞭子 变 biàn 变化
遍 biàn 遍地 篇 biān 文章 编 biān 编织
贬 biǎn 贬低 扁 biǎn 扁担 辨 biàn 辨别
辩 biàn 辩论 辫 biàn 辫子 标 biāo 标准
表 biǎo 手表 别 bié 别人 宾 bīn 宾客
濒 bīn 濒临 冰 bīng 冰块 丙 bǐng 丙方
病 bìng 生病 并 bìng 并且 拨 bō 拨动
波 bō 波浪 菠 bō 菠菜 伯 bó 大伯
博 bó 博大 薄 bó 单薄 捕 bǔ 捕鱼
卜 bǔ 萝卜 补 bǔ 补充 布 bù 布匹
步 bù 步伐 不 bù 不用 部 bù 部分
猜 cāi 猜测 裁 cái 剪裁 才 cái 才好
财 cái 财富 菜 cài 饭菜 采 cǎi 采摘
彩 cǎi 彩色 参 cān 参加 餐 cān 午餐
残 cán 残缺 惭 cán 惭愧 灿 càn 灿烂
苍 cāng 苍茫 藏 cáng 收藏 操 cāo 操练
草 cǎo 青草 册 cè 手册 策 cè 计策
测 cè 测量 层 céng 一层 曾 céng 曾经
差 chā 误差 拆 chāi 拆开 柴 chái 木柴
搀 chān 搀扶 蝉 chán 蝉叫 昌 chāng 昌盛
唱 chàng 唱歌 抄 chāo 抄写 吵 chǎo 吵闹
朝 cháo 朝向 车 chē 汽车 扯 chě 拉扯
撤 chè 撤退 尘 chén 灰尘 臣 chén 大臣
沉 chén 沉默 辰 chén 星辰 趁 chèn 趁机
撑 chēng 撑伞 城 chéng 城市 诚 chéng 诚实
成 chéng 成功 承 chéng 承担 程 chéng 工程
惩 chéng 惩罚 尺 chǐ 尺子 赤 chì 赤脚
翅 chì 翅膀 冲 chōng 冲锋 种 chóng 重复
崇 chóng 崇高 宠 chǒng 宠爱 抽 chōu 抽出
酬 chóu 酬谢 愁 chóu 发愁 丑 chǒu 丑陋
臭 chòu 臭气 出 chū 出去 初 chū 初中
除 chú 废除 厨 chú 厨房 锄 chú 锄头
楚 chǔ 清楚 处 chǔ 处理 触 chù 感触
穿 chuān 穿衣 船 chuán 轮船 窗 chuāng 窗户
从 cóng 从前 丛 cóng 草丛 粗 cū 粗心
醋 cù 食醋 错 cuò 错误 搭 dā 搭桥
达 dá 到达 答 dá 回答 打 dǎ 打架
大 dà 大人 丹 dān 丹砂 担 dān 担心
弹 dàn 子弹 淡 dàn 淡水 当 dāng 当时
挡 dǎng 阻挡 党 dǎng 党派 得 dé 获得
德 dé 品德 等 děng 等待 邓 dèng 姓氏
低 dī 低下 底 dǐ 底部 地 dì 大地
递 dì 递给 抵 dǐ 抵达 第 dì 第几
帝 dì 帝王 颠 diān 颠倒 点 diǎn 点心
电 diàn 电视 店 diàn 商店 垫 diàn 垫子
钓 diào 钓鱼 掉 diào 掉落 爹 diē 父亲
盯 dīng 盯着 定 dìng 一定 东 dōng 东方
冬 dōng 冬天 栋 dòng 栋梁 洞 dòng 山洞
都 dōu 都是 斗 dǒu 北斗 抖 dǒu 发抖
陡 dǒu 陡峭 逗 dòu 逗笑 读 dú 读书
堵 dǔ 堵塞 杜 dù 杜绝 肚 dù 肚子
端 duān 端正 短 duǎn 短处 缎 duàn 绸缎
堆 duī 堆积 对 duì 对付 多 duō 许多
躲 duǒ 躲藏 度 duó 揣度 朵 duǒ 花朵
夺 duó 争夺 惰 duò 懒惰 蛾 é 飞蛾
额 é 额头 饿 è 饥饿 鳄 è 鳄鱼
扼 è 扼杀 二 èr 第二 发 fā 出发
帆 fān 帆船 翻 fān 翻身 繁 fán 繁华
反 fǎn 相反 犯 fàn 犯罪 饭 fàn 吃饭
贩 fàn 商贩 方 fāng 方形 防 fáng 预防
放 fàng 放学 飞 fēi 飞机 费 fèi 浪费
粉 fěn 粉色 奋 fèn 奋斗 份 fèn 股份
丰 fēng 丰收 封 fēng 信封 蜂 fēng 蜜蜂
峰 fēng 山峰 风 fēng 大风 奉 fèng 奉献
否 fǒu 否定 佛 fó 佛像 扶 fú 扶手
幅 fú 一幅 服 fú 服从 浮 fú 漂浮
符 fú 符号 福 fú 福字 伏 fú 伏天
赴 fù 赴约 副 fù 副手 腹 fù 肚子
富 fù 富裕 盖 gài 瓶盖 甘 gān 甘甜
干 gān 干净 竿 gān 竹竿 肝 gān 肝脏
感 gǎn 感动 敢 gǎn 果敢 藁 gǎo 稿纸
镐 gǎo 镐头 告 gào 告诉 割 gē 割麦
歌 gē 歌曲 隔 gé 隔开 鸽 gē 鸽子
个 gè 个人 跟 gēn 跟着 根 gēn 树根
耕 gēng 耕田 功 gōng 功夫 攻 gōng 攻克
公 gōng 公共 宫 gōng 宫殿 弓 gōng 弓箭
沟 gōu 水沟 钩 gōu 鱼钩 狗 gǒu 小狗
苟 gǒu 苟且 构 gòu 构成 够 gòu 足够
购 gòu 购买 孤 gū 孤单 菇 gū 蘑菇
鼓 gǔ 敲鼓 骨 gǔ 骨头 古 gǔ 古代
谷 gǔ 谷子 固 gù 坚固 故 gù 故事
顾 gù 照顾 挂 guà 挂念 拐 guǎi 拐弯
怪 guài 奇怪 关 guān 关系 官 guān 当官
棺 guān 棺材 冠 guān 冠军 管 guǎn 管理
馆 guǎn 宾馆 广 guǎng 广场 光 guāng 阳光
归 guī 归还 龟 guī 乌龟 规 guī 规矩
贵 guì 宝贵 柜 guì 衣柜 桂 guì 桂花
滚 gǔn 翻滚 棍 gǔn 木棍 国 guó 国家
过 guò 经过 锅 guō 铁锅 果 guǒ 果实
哈 hā 哈欠 海 hǎi 海洋 害 hài 害怕
函 hán 信函 含 hán 含有 寒 hán 寒冷
喊 hǎn 喊叫 汗 hàn 汗水 汉 hàn 汉字
好 hào 爱好 号 hào 号码 喝 hē 喝水
禾 hé 禾苗 河 hé 黄河 合 hé 合作
核 hé 核桃 盒 hé 盒子 贺 hè 祝贺
黑 hēi 黑暗 狠 hěn 狠心 很 hěn 非常
恨 hèn 仇恨 横 héng 横着 红 hóng 红色
洪 hóng 洪水 宏 hóng 宏大 候 hòu 时候
后 hòu 后来 呼 hū 呼吸 忽 hū 忽然
狐 hú 狐狸 胡 hú 胡须 蝴蝶 húdie 蝴蝶
护 hù 保护 华 huá 中华 花 huā 花朵
化 huà 化妆 划 huá 划船 坏 huài 破坏
怀 huái 想念 还 huán 归还 环 huán 环境
黄 huáng 黄色 挥 huī 挥手 灰 huī 灰色
回 huí 回家 毁 huǐ 毁坏 会 huì 开会
汇 huì 汇合 绘 huì 绘画 慧 huì 聪明
火 huǒ 大火 货 huò 货物 祸 huò 灾祸
鸡 jī 公鸡 激 jī 激动 几 jǐ 几个
机 jī 飞机 积 jī 积木 饥 jī 饥饿
基 jī 基础 激 jī 激烈 畸 jī 畸形
击 jī 打击 肌 jī 肌肉 绩 jì 成绩
技 jì 技术 际 jì 天地 季 jì 四季
记 jì 记住 既 jì 既然 继 jì 继续
寄 jì 寄信 纪 jì 年纪 吉 jí 吉祥
及 jí 及时 即 jí 即使 急 jí 着急
集 jí 集合 己 jǐ 自己 技 jì 手艺
际 jì 天际 记 jì 日记 忌 jì 忌讳
佳 jiā 佳节 家 jiā 家庭 加 jiā 增加
驾 jià 驾车 假 jiǎ 假如 检 jiǎn 检查
见 jiàn 见面 剑 jiàn 宝剑 件 jiàn 一件
建 jiàn 建设 健 jiàn 健康 姜 jiāng 生姜
疆 jiāng 边疆 将 jiāng 将军 浆 jiāng 豆浆
交 jiāo 交流 叫 jiào 叫喊 教 jiào 教育
接 jiē 接应 街 jiē 大街 节 jié 节日
结 jié 打结 杰 jié 杰出 捷 jié 敏捷
今 jīn 今天 斤 jīn 斤两 巾 jīn 毛巾
筋 jīn 筋骨 金 jīn 金色 紧 jǐn 紧张
锦 jǐn 锦缎 仅 jǐn 仅仅 近 jìn 附近
进 jìn 前进 禁 jìn 禁止 尽 jìn 尽力
经 jīng 经过 惊 jīng 惊讶 精 jīng 精华
睛 jīng 眼睛 井 jǐng 水井 景 jǐng 风景
警 jǐng 警察 静 jìng 安静 净 jìng 干净
敬 jìng 尊敬 径 jìng 小路 竟 jìng 竟然
境 jìng 环境 镜 jìng 镜子 鲸 jīng 鲸鱼
久 jiǔ 永久 酒 jiǔ 白酒 舅 jiù 舅舅
救 jiù 救命 居 jū 居住 局 jú 局面
举 jǔ 举手 剧 jù 京剧 具 jù 具体
据 jù 依据 距 jù 距离 巨 jù 巨大
聚 jù 聚集 捐 juān 捐款 娟 juān 娟秀
倦 juàn 疲倦 觉 jué 觉得 决 jué 决心
绝对 jué 绝对 均匀 jūn 均匀 军 jūn 军队
君 jūn 君子 卡 kǎ 卡片 开 kāi 打开
看 kàn 看见 刊 kān 报纸 抗 kàng 抵抗
扛 káng 扛起 烤 kǎo 烘烤 客 kè 客人
课 kè 课堂 可 kě 可是 渴 kě 口渴
肯 kěn 肯定 空 kōng 天空 恐 kǒng 恐怕
孔 kǒng 孔洞 扣 kòu 扣子 口 kǒu 人口
哭 kū 大哭 枯 kū 枯黄 苦 kǔ 辛苦
裤 kù 裤子 块 kuài 一块 快 kuài 快乐
宽 kuān 宽阔 筐 kuāng 竹筐 狂 kuáng 疯狂
矿 kuàng 矿产 亏 kuī 吃亏 愧 kuì 惭愧
捆 kǔn 捆绑 拉 lā 拉手 来 lái 来往
蓝 lán 蓝天 拦 lán 拦住 篮 lán 篮子
懒 lǎn 懒惰 览 lǎn 浏览 烂 làn 灿烂
郎 láng 新郎 浪 làng 海浪 捞 lāo 捞鱼
劳 láo 劳动 老 lǎo 老师 脑 nǎo 脑袋
乐 lè 欢乐 雷 léi 雷声 类 lèi 分类
冷 lěng 寒冷 梨 lí 鸭梨 理 lǐ 管理
李 lǐ 李子 鲤 lǐ 鲤鱼 历 lì 历史
丽 lì 美丽 利 lì 利益 立 lì 站立
粒 lì 米粒 连 lián 连长 莲 lián 莲花
练 liàn 练习 脸 liǎn 脸面 良 liáng 良好
凉 liáng 凉爽 两 liǎng 两个 亮 liàng 明亮
梁 liáng 桥梁 林 lín 树林 淋 lín 淋雨
另 lìng 另外 令 lìng 命令 龙 lóng 龙
笼 lóng 笼子 楼 lóu 高楼 漏 lòu 漏洞
路 lù 马路 录 lù 记录 露 lù 露珠
陆 lù 大陆 鹿 lù 小鹿 绿 lǜ 绿色
驴 lǘ 毛驴 吕 lǚ 姓氏 侣 lǚ 伴侣
乱 luàn 乱说 掠 lüè 掠夺 轮 lún 车轮
论 lún 议论 罗 luó 罗网 萝 luó 萝卜
骆 luò 骆驼 落 luò 落下 马 mǎ 骏马
买 mǎi 买卖 麦 mài 麦子 卖 mài 卖出
慢 màn 缓慢 猫 māo 猫 眉 méi 眉毛
梅 méi 梅花 媒 méi 媒婆 每 měi 每个
美 měi 美丽 妹 mèi 妹妹 门 mén 门口
蒙 méng 迷糊 梦 mèng 做梦 迷 mí 迷路
谜 mí 谜语 密 mì 秘密 棉 mián 棉花
免 miǎn 免费 勉 miǎn 勉强 秒 miǎo 一秒
妙 miào 美妙 灭 miè 消灭 民 mín 人民
明 míng 明天 名 míng 名字 鸣 míng 鸟叫
命 mìng 生命 模 mú 模样 母 mǔ 母亲
目 mù 目光 木 mù 木头 男 nán 男子
南 nán 南方 奶 nǎi 奶奶 难 nán 困难
脑 nǎo 脑袋 闹 nào 热闹 嫩 nèn 嫩芽
能 néng 能够 鸟 niǎo 飞鸟 捏 niē 捏住
聂 niè 聂耳 宁 níng 安宁 牛 niú 黄牛
弄 nòng 摆弄 暖 nuǎn 温暖 怒 nù 愤怒
努 nǔ 努力 女 nǚ 女子 农 nóng 农民
挪 nuó 挪动 诺 nuò 承诺 拍 pāi 拍手
排 pái 排队 牌 pái 招牌 派 pài 派发
跑 pǎo 快跑 泡 pào 泡沫 炮 pào 大炮
配 pèi 配合 盆 pén 脸盆 喷 pēn 喷出
朋 péng 朋友 棚 péng 棚子 披 pī 雨披
拼 pīn 拼命 瓶 píng 瓶子 苹 píng 苹果
破 pò 破碎 七 qī 七天 漆 qī 油漆
欺 qī 欺负 妻 qī 妻子 骑 qí 骑车
齐 qí 整齐 旗 qí 红旗 奇 qí 奇怪
起 qǐ 起来 汽 qì 汽车 器 qì 机器
弃 qì 抛弃 恰 qià 恰好 牵 qiān 手牵手
签 qiān 签字 浅 qiǎn 浅色 枪 qiāng 手枪
强 qiáng 强壮 桥 qiáo 桥梁 巧 qiǎo 巧妙
亲 qīn 亲人 清 qīng 清水 秋 qiū 秋天
球 qiú 皮球 求 qiú 求助 区 qū 区域
曲 qǔ 歌曲 去 qù 回去 全 quán 全部
劝 quàn 劝说 群 qún 群众 燃 rán 燃烧
染 rǎn 染红 热 rè 热情 人 rén 人民
任 rèn 任务 日 rì 日子 容 róng 容易
肉 ròu 猪肉 柔 róu 柔软 如 rú 如果
入 rù 进入 锐 ruì 尖锐 瑞 ruì 祥瑞
润 rùn 润湿 弱 ruò 弱小 撒 sā 张开
洒 sǎ 洒水 三 sān 三个 伞 sǎn 雨伞
散 sàn 散开 伤 shāng 伤害 商 shāng 商店
赏 shǎng 奖赏 尚 shàng 高尚 上 shàng 上面
舌 shé 舌头 舍 shě 宿舍 身 shēn 身体
深 shēn 深处 审 shěn 审判 伸 shēn 伸手
神 shén 神奇 生 shēng 花生 升 shēng 上升
湿 shī 湿地 诗 shī 诗歌 师 shī 老师
师 shī 老师 狮 shī 狮子 十 shí 十个
时 shí 时间 识 shí 认识 事 shì 事情
手 shǒu 手指 受 shòu 难受 书 shū 书本
树 shù 大树 数 shǔ 数数 顺 shùn 顺利
说 shuō 说话 丝 sī 丝线 松 sōng 松树
搜 sōu 搜索 苏 sū 苏州 诉 sù 告诉
缩 suō 缩小 随 suí 随便 孙 sūn 孙子
索 suǒ 索性 他 tā 他们 她 tā 她们
台 tái 台风 太 tài 太阳 贪 tān 贪心
谈 tán 谈话 弹 tán 弹琴 堂 táng 课堂
汤 tāng 汤 躺 tǎng 躺下 烫 tàng 烫伤
逃 táo 逃跑 桃 táo 桃子 特 tè 特殊
提 tí 提水 替 tì 代替 体 tǐ 体育
天 tiān 天空 添 tiān 添加 田 tián 田地
听 tīng 听话 铁 tiě 铁器 厅 tīng 客厅
同 tóng 同学 痛 tòng 疼痛 头 tóu 头发
投 tóu 投入 图 tú 地图 土 tǔ 土地
兔 tù 兔子 团 tuán 团结 推 tuī 推车
腿 tuǐ 腿脚 吞 tūn 吞下 拖 tuō 拖拉
脱 tuō 脱下 妥 tuǒ 妥当 驼 tuó 骆驼
挖 wā 挖土 瓦 wǎ 瓦片 外 wài 外面
玩 wán 玩耍 完 wán 完成 万 wàn 万一
望 wàng 希望 威 wēi 威风 未 wèi 未来
为 wèi 因为 位 wèi 位置 文 wén 文化
闻 wén 新闻 稳 wěn 稳定 我 wǒ 我们
屋 wū 房屋 五 wǔ 五个 物 wù 物品
武 wǔ 武器 雾 wù 大雾 西 xī 西方
吸 xī 吸收 希 xī 希望 稀 xī 稀少
溪 xī 小溪 息 xī 休息 夕 xī 夕阳
习 xí 习惯 细 xì 细线 系 xì 关系
戏 xì 游戏 洗 xǐ 洗衣 喜 xǐ 喜欢
下 xià 下面 夏 xià 夏天 险 xiǎn 危险
现 xiàn 现在 相 xiàng 照相 想 xiǎng 想念
小 xiǎo 小心 校 xiào 学校 些 xiē 一些
邪 xié 邪恶 协 xié 协助 写 xiě 写字
歇 xiē 休息 新 xīn 新书 心 xīn 心里
信 xìn 信息 星 xīng 星星 行 xíng 走路
形 xíng 形状 型 xíng 类型 休 xiū 休息
需 xū 需要 虚 xū 虚心 许 xǔ 许多
叙 xù 叙述 序 xù 顺序 宣 xuān 宣布
悬 xuán 悬挂 旋 xuán 旋转 选 xuǎn 选择
学 xué 学生 雪 xuě 雪花 血 xuè 血液
牙 yá 牙齿 沿 yán 沿海 言 yán 说话
严 yán 严格 燕 yàn 燕子 阳 yáng 太阳
杨 yáng 杨树 养 yǎng 养育 野 yě 田野
页 yè 一页 医 yī 医院 衣 yī 衣服
依 yī 依靠 已 yǐ 已经 以 yǐ 以后
椅 yǐ 椅子 乙 yǐ 乙方 意 yì 意思
义 yì 意义 艺 yì 手艺 异 yì 不同
易 yì 容易 忆 yì 回忆 因 yīn 因为
音 yīn 音乐 银 yín 白银 阴 yīn 阴天
引 yǐn 引进 饮 yǐn 饮水 印 yìn 图章
英 yīng 英雄 应 yīng 应该 迎 yíng 欢迎
影 yǐng 电影 用 yòng 用处 优 yōu 优秀
幼 yòu 幼小 又 yòu 又 右 yòu 右手
余 yú 多余 鱼 yú 鱼儿 雨 yǔ 下雨
语 yǔ 语文 圆 yuán 圆形 远 yuǎn 远近
原 yuán 原来 愿 yuàn 愿望 月 yuè 月亮
越 yuè 越过 云 yún 白云 运 yùn 运动
酝 yùn 酝酿 载 zài 载重 灾 zāi 灾难
再 zài 再次 在 zài 现在 咱 zán 咱们
赞 zàn 赞美 暂 zàn 暂时 脏 zāng 肮脏
遭 zāo 遭遇 早 zǎo 早晨 澡 zǎo 洗澡
枣 zǎo 红枣 杂 zá 杂志 灶 zào 炉灶
责 zé 责任 贼 zéi 小偷 增 zēng 增加
赠 zèng 赠送 扎 zhā 扎手 闸 zhá 闸门
宅 zhái 住宅 摘 zhāi 摘花 斋 zhāi 斋饭
展 zhǎn 展开 占 zhàn 占领 战 zhàn 打仗
张 zhāng 张开 章 zhāng 文章 掌 zhǎng 手掌
长 zhǎng 长大 丈 zhàng 万丈 杖 zhàng 拐杖
召 zhào 号召 赵 zhào 赵国 照 zhào 照片
这 zhè 这里 真 zhēn 真正 针 zhēn 打针
珍 zhēn 珍贵 诊 zhěn 诊所 振 zhèn 振奋
震 zhèn 震动 镇 zhèn 小镇 蒸 zhēng 蒸煮
睁 zhēng 睁眼 挣 zhèng 挣扎 征 zhēng 长征
证 zhèng 证据 之 zhī 的 知 zhī 知道
直 zhí 直线 值 zhí 值日 执 zhí 固执
指 zhǐ 手指 纸 zhǐ 白纸 只 zhǐ 只有
织 zhī 毛衣 枝 zhī 树枝 汁 zhī 果汁
中 zhōng 中国 种 zhǒng 种子 重 zhòng 重量
众 zhòng 大众 周 zhōu 周围 州 zhōu 贵州
舟 zhōu 小舟 住 zhù 住下 注 zhù 注意
柱 zhù 柱子 祝 zhù 祝福 抓 zhuā 抓住
专 zhuān 专门 转 zhuǎn 转身 装 zhuāng 服装
庄 zhuāng 村庄 撞 zhuàng 撞坏 追 zhuī 追赶
锥 zhuī 锥子 准 zhǔn 准确 捉 zhuō 捉虫
桌 zhuō 桌子 琢 zhuó 琢磨 字 zì 文字
自 zì 自己 总 zǒng 总之 组 zǔ 小组
祖 zǔ 祖先 做 zuò 做饭 坐 zuò 坐下
作 zuō 作坊 左 zuǒ 左边 座 zuò 座位
""".split()

added = 0
i = 0
while i < len(chars) - 1:
    ch = chars[i]
    py = chars[i+1]
    me = chars[i+2] if i+2 < len(chars) else ''
    if len(ch) == 1 and not ch.isascii():
        ins(ch, py, me)
        added += 1
        i += 3 if me else 2
    else:
        i += 1

conn.commit()
cur.execute("SELECT COUNT(*) FROM characters")
print(f"Total: {cur.fetchone()[0]}, Added: {added}")
conn.close()