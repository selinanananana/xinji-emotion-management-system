from flask import Flask, request, jsonify
from snownlp import SnowNLP
from flask_cors import CORS
import requests

app = Flask(__name__)
app.config['JSON_AS_ASCII'] = False
CORS(app)

# 情绪词典
emotion_dict = {
    "愤怒": [
        "愤怒", "生气", "气死", "火大", "怒", "讨厌", "恼火", "不满", "烦躁", "气愤", "气恼", "炸毛", "抓狂", "愤慨"
    ],
    "悲伤": [
        "难过", "伤心", "痛苦", "哭", "心碎", "绝望", "不开心", "沮丧", "失落", "难受", "郁闷", "孤单", "无助", "消沉", "惆怅"
    ],
    "焦虑": [
        "焦虑", "担心", "紧张", "害怕", "恐惧", "不安", "忐忑", "忧虑", "烦恼", "惴惴不安", "压力大", "心慌", "恐慌"
    ],
    "惊喜": [
        "惊喜", "惊讶", "意外", "激动", "太棒了", "开心", "高兴", "喜悦", "兴奋", "欣喜", "惊艳", "惊奇", "乐开花"
    ],
    "厌倦": [
        "累", "疲惫", "倦", "崩溃", "麻木", "撑不住", "疲劳", "困", "心累", "乏力", "倦怠", "疲惫不堪", "透支", "筋疲力尽"
    ]
}
NEGATIVE_EMOTIONS = ["愤怒", "悲伤", "焦虑", "厌倦"]
POSITIVE_EMOTIONS = ["惊喜"]

# 程度副词
degree_words = {
    "非常": 0.25, "特别": 0.20, "超级": 0.30, "极其": 0.35, "太": 0.15,
    "有点": -0.10, "稍微": -0.05
}

# 否定词
negation_words = ["不", "不是", "没", "没有", "别", "无"]


def detect_emotion(text):
    for emotion, words in emotion_dict.items():
        if any(word in text for word in words):
            return emotion
    return None


# ------------------ 更科学的情绪评分 ------------------ #
def calculate_emotion_score(text, base, mood):
    # 默认使用 SnowNLP，但权重很低
    score = base * 0.4

    # 程度副词
    booster = 0
    for w, weight in degree_words.items():
        if w in text:
            booster += weight

    # 否定词
    negation = 0
    for w in negation_words:
        if w in text:
            negation += 0.2

    # 如果是明确负向情绪，直接压分
    if mood in NEGATIVE_EMOTIONS:
        score = 0.25 + booster - negation

    # 如果是明确正向情绪，抬高分
    elif mood in POSITIVE_EMOTIONS:
        score = 0.75 + booster

    # 无明显情绪，用 SnowNLP 微调
    else:
        score = score + booster - negation

    return max(0.05, min(score, 0.95))

# ------------------ 生成AI建议 ------------------ #
def generate_advice(mood, text):
    url = "https://api.siliconflow.cn/v1/chat/completions"
    headers = {
        "Authorization": "Bearer sk-gocxxyxzqyxhjsizthzxpywtxxzjxaquueeoesqvrxdvsfng",
        "Content-Type": "application/json"
    }
    payload = {
        "model": "THUDM/GLM-4-9B-0414",
        "messages": [
            {
                "role": "system",
                "content": "你是一名温柔的情绪陪伴师，会根据不同情绪给出针对性的建议。回复限制在两句话内，避免空话套话。"
            },
            {
                "role": "user",
                "content": f"用户情绪：{mood}\n用户说：{text}\n请给出暖心建议："
            }
        ],
        "temperature": 0.7
    }

    response = requests.post(url, headers=headers, json=payload, timeout=60)
    print("=== API 原始响应 ===")
    print("Status code:", response.status_code)
    print("Text:", response.text)
    print("===================")

    try:
        data = response.json()
        return data["choices"][0]["message"]["content"].strip()
    except:
        return "情绪是需要被理解的，希望你能对自己温柔一点。🤍"


# ------------------ POST API ------------------ #
@app.route('/sentiment', methods=['POST'])
def sentiment_analysis():
    data = request.get_json()
    text = data.get('text', '').strip()

    if not text:
        return jsonify({'error': 'No text provided'}), 400

    # 识别情绪类别
    detailed_mood = detect_emotion(text)

    # SnowNLP 基础分
    s = SnowNLP(text)
    base = s.sentiments

    # 没识别到情绪才用 SnowNLP 判断
    if not detailed_mood:
        if base > 0.6:
            detailed_mood = "积极"
        elif base < 0.4:
            detailed_mood = "低落"
        else:
            detailed_mood = "中性"

    # 用“情绪 + 文本”重新算分
    score = calculate_emotion_score(text, base, detailed_mood)

    advice = generate_advice(detailed_mood, text)

    return jsonify({
        "text": text,
        "score": round(score, 3),
        "mood": detailed_mood,
        "advice": advice
    })


if __name__ == '__main__':
    app.run(host="127.0.0.1", port=5000, debug=True)
