# -*- coding: utf-8 -*-
"""Batch 14-18: More characters to reach 5000"""
import sqlite3
DB = r"D:\AS_Projects\MyApplication\app\src\main\assets\characters.db"
conn = sqlite3.connect(DB)
cur = conn.cursor()
def ins(ch, py, me=""):
    try: cur.execute("INSERT OR IGNORE INTO characters VALUES (?,?,?,?)", (ch, py, me, ""))
    except: pass

c = """
吧 ba 语气词
呢 ne 语气词
吗 ma 语气词
啊 a 语气词
哦 o 语气词
唉 ai 叹气
哎 ai 语气
喂 wei 招呼
哼 heng 哼
哈 ha 哈哈
嚯 huo 嚯
哟 yo 哟
呢 ne 呢
嘛 ma 嘛
呗 bei 呗
哎 ai 哎
哎呀 ay 哎呀
哎哟 yo 哎哟
喂 woi 喂呀
阿 a 阿姨
啊 a 啊呀
呵 he 呵呵
啥 sha 什么
咋 zha 怎么
甭 beng 不用
甭甭 beng 甭
哪 nǎ 哪儿
咋 zha 咋办
怎 zen 怎么
恁 nen 那么
俺 an 我
咱 zan 咱们
人家 rénjiā 人家
自己 zìjǐ 自己
自个 zìgè 自个
别人 biérén 别人
人家 rénjiā 人家
大伙 dàhuǒ 大伙
大家 dàjiā 大家
旁人 pángrén 旁人
他人 tārén 他人
旁人 pángrén 旁人
亲戚 qīnqi 亲戚
朋友 péngyou 朋友
同学 tóngxué 同学
邻居 línjū 邻居
同事 tóngshì 同事
领导 lǐngdǎo 领导
老板 lǎobǎn 老板
老师 lǎoshī 老师
学生 xuéshēng 学生
医生 yīshēng 医生
护士 hùshi 护士
工人 gōngrén 工人
农民 nóngmín 农民
商人 shāngrén 商人
司机 sījī 司机
警察 jǐngchá 警察
记者 jìzhě 记者
作家 zuòjiā 作家
画家 huàjiā 画家
演员 yǎnyuán 演员
歌手 gēshǒu 歌手
舞蹈家 wǔdǎojiā 舞蹈家
科学家 kēxuéjiā 科学家
工程师 gōngchéngshī 工程师
设计师 shèjìshī 设计师
律师 lǜshī 律师
会计 kuàijì 会计
经理 jīnglǐ 经理
秘书 mìshū 秘书
服务员 fúwùyuán 服务员
厨师 chúshī 厨师
清洁工 qīngjiégōng 清洁工
农民 nóngmín 农民
战士 zhànshì 战士
运动员 yùndòngyuán 运动员
教练 jiàoliàn 教练
裁判 cáipàn 裁判
队长 duìzhǎng 队长
队员 duìyuán 队员
同学 tóngxué 同学
朋友 péngyou 朋友
伙伴 huǒbàn 伙伴
邻居 línjū 邻居
同事 tóngshì 同事
""".split()

# More characters from frequency lists
more = """
把 bǎ 把握
的 dí 的确
地 dì 土地
得 dé 得意
着 zhe 看着
了 le 了解
过 guo 过去
在 zài 在意
从 cóng 从前
为 wèi 因为
以 yǐ 所以
和 hé 和平
与 yǔ 与其
但 dàn 但是
只 zhǐ 只有
还 hái 还有
也 yě 也好
就 jiù 就是
都 dōu 都是
已 yǐ 已经
曾 céng 曾经
经 jīng 经过
被 bèi 被子
让 ràng 让步
把 bǎ 把手
将 jiāng 将军
把 bǎ 把握
被 bèi 被动
把 bǎ 把握
被 bèi 被子
把 bǎ 把手
被 bèi 被告
"""

all_text = ' '.join(c) + ' ' + more
lines = all_text.strip().split()
added = 0
i = 0
while i < len(lines) - 1:
    ch = lines[i]
    py = lines[i+1]
    me = lines[i+2] if i+2 < len(lines) and not lines[i+2].startswith('(') else ''
    if len(ch) == 1 and ch.isalpha() and not ch.isascii():
        ins(ch, py, me)
        added += 1
        i += 3 if me else 2
    else:
        i += 1

conn.commit()
cur.execute("SELECT COUNT(*) FROM characters")
r = cur.fetchone()
print(f"Total: {r[0]}, Added: {added}")
conn.close()