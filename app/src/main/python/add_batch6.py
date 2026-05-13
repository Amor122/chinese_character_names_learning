# -*- coding: utf-8 -*-
"""Batch 6 - Adjectives and common chars"""
import sqlite3
DB = r"D:\AS_Projects\MyApplication\app\src\main\assets\characters.db"
conn = sqlite3.connect(DB)
cur = conn.cursor()
def ins(ch, py, me=""):
    try: cur.execute("INSERT OR IGNORE INTO characters VALUES (?,?,?,?)", (ch, py, me, ""))
    except: pass

batch = """
美 mei 美丽
好 hao 好人
新 xin 新手
旧 jiu 旧物
老 lao 老人
少 shao 少年
多 duo 多数
少 shao 少量
早 zao 早晨
晚 wan 晚上
快 kuai 快速
慢 man 慢慢
高 gao 高低
低 di 低下
大 da 大小
小 xiao 小心
长 chang 长短
短 duan 短处
远 yuan 远方
近 jin 近处
宽 kuan 宽广
窄 zhai 狭窄
深 shen 深处
浅 qian 浅水
重 zhong 重量
轻 qing 轻松
胖 pang 肥胖
瘦 shou 瘦弱
粗 cu 粗糙
细 xi 精细
好 hao 好的
坏 huai 坏人
对 dui 正确
错 cuo 错误
是 shi 是的
非 fei 不是
真 zhen 真的
假 jia 假的
正 zheng 正确
负 fu 负数
公 gong 公共
私 si 私人
明 ming 明天
暗 an 黑暗
亮 liang 明亮
暗 an 暗色
清 qing 清楚
浊 zhuo 浑浊
净 jing 干净
脏 zang 脏乱
整 zheng 整齐
乱 luan 混乱
安 an 安全
危 wei 危险
难 nan 困难
易 yi 容易
简 jian 简单
复 fu 复杂
特 te 特别
普 pu 普通
珍 zhen 珍贵
贵 gui 昂贵
贱 jian 便宜
重 zhong 重要
轻 qing 轻微
新 xin 新颖
旧 jiu 陈旧
好 hao 好看
坏 huai 坏掉
美 mei 美丽
丑 chou 丑陋
香 xiang 香气
臭 chou 臭气
甜 tian 甜蜜
苦 ku 苦味
酸 suan 酸味
咸 xian 咸味
淡 dan 淡薄
浓 nong 浓厚
温 wen 温暖
热 re 炎热
冷 leng 寒冷
凉 liang 凉爽
湿 shi 潮湿
干 gan 干燥
柔 rou 柔软
硬 ying 坚硬
脆 cui 干脆
韧 ren 韧性
厚 hou 厚重
薄 bao 单薄
宽 kuan 宽阔
窄 zhai 狭窄
高 gao 高大
矮 ai 矮小
胖 pang 肥胖
瘦 shou 瘦弱
长 chang 长久
短 duan 短暂
快 kuai 快速
慢 man 缓慢
强 qiang 强大
弱 ruo 弱小
勇 yong 勇敢
怯 qie 胆怯
酷 ku 酷热
严 yan 严寒
暑 shu 炎热
寒 han 寒冷
"""
lines = batch.strip().split('\n')
added = 0
for line in lines:
    line = line.strip()
    if not line: continue
    parts = line.split()
    if len(parts) >= 2:
        ch, py = parts[0], parts[1]
        me = ' '.join(parts[2:]) if len(parts) > 2 else ''
        if len(ch) == 1: ins(ch, py, me); added += 1
conn.commit()
cur.execute("SELECT COUNT(*) FROM characters")
r = cur.fetchone()
print(f"Total: {r[0]}, Added: {added}")
conn.close()