<template>
  <div class="stress-container">
    <!-- 最近测评卡片 -->
    <el-card class="stress-card mb16 stress-card-center" :style="{ background: getGradientColor(lastScore) }">
      <h3 class="result-title">{{ lastScore === '-' ? '暂无测评' : '最近一次压力测评' }}</h3>
      <p class="result-score">{{ lastScore }}</p>
      <p class="result-level">{{ lastLevel }}</p>
      <div class="btn-group">
        <el-button
          type="text"
          size="medium"
          @click="openSurveyDialog"
          class="contrast-btn"
        >
          开始压力自测
        </el-button>
      </div>
    </el-card>

    <!-- 压力变化趋势 -->
    <el-card class="stress-card mb16">
      <trend-chart :user-id="userId" />
    </el-card>

    <!-- 历史压力报告 -->
    <el-card class="stress-card mb16">
      <h3 class="card-title">📑 历史压力报告</h3>
      <div class="table-wrapper">
        <el-table
          :data="surveyList"
          v-loading="loading"
          stripe
          border
          @row-click="handleRowClick"
        >
          <el-table-column prop="createTime" label="时间" width="200" align="center">
            <template #default="{ row }">{{ row.createTime.substring(0,19) }}</template>
          </el-table-column>
          <el-table-column prop="scoreTotal" label="得分" width="100" align="center" />
          <el-table-column prop="level" label="压力等级" align="center" />
        </el-table>
      </div>
    </el-card>

    <!-- 历史详情弹窗 -->
    <el-dialog title="压力详情" :visible.sync="dialogVisible" width="500px" append-to-body>
      <div v-if="selectedSurvey">
        <p><b>日期：</b>{{ selectedSurvey.createTime }}</p>
        <p><b>得分：</b>{{ selectedSurvey.scoreTotal }}</p>
        <p><b>压力等级：</b>{{ selectedSurvey.level }}</p>
        <p><b>答案：</b></p>
        <ul>
          <li v-for="(answer, index) in parsedAnswers" :key="index">
            {{ answer.question }} → {{ answer.answer }}
          </li>
        </ul>
      </div>
      <span slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible=false">关闭</el-button>
      </span>
    </el-dialog>

    <!-- 测评问卷弹窗 -->
    <el-dialog title="压力自测问卷" :visible.sync="dialogOpen" width="650px" append-to-body>
      <el-form :model="answers" label-position="top">
        <div v-for="(q,index) in questions" :key="index" class="question-block">
          <h4>{{ index+1 }}. {{ q.title }}</h4>
          <el-radio-group v-model="answers[index]">
            <el-radio :label="0">从不</el-radio>
            <el-radio :label="1">偶尔</el-radio>
            <el-radio :label="2">有时</el-radio>
            <el-radio :label="3">经常</el-radio>
            <el-radio :label="4">总是</el-radio>
          </el-radio-group>
        </div>
      </el-form>
      <div slot="footer">
        <el-button @click="dialogOpen=false">取消</el-button>
        <el-button type="primary" plain @click="submitSurvey">提交测评</el-button>
      </div>
    </el-dialog>

    <!-- 提交结果弹窗 -->
    <el-dialog title="测评结果" :visible.sync="resultOpen" width="500px" append-to-body>
      <h2 style="text-align:center;">总得分：{{ scoreTotal }}</h2>
      <p style="text-align:center;font-size:18px;color:#409EFF;">压力等级：{{ stressLevel }}</p>
      <p style="white-space:pre-line;margin-top:20px;">{{ suggestion }}</p>
      <div slot="footer">
        <el-button type="primary" plain @click="resultOpen=false">确定</el-button>
      </div>
    </el-dialog>

  </div>
</template>

<script>
import TrendChart from "./trend.vue";
import { addSurvey, listSurvey } from "@/api/stress_survey/survey";
import { getUserProfile } from "@/api/system/user";

export default {
  name:"StressSurvey",
  components:{TrendChart},
  data(){
    return {
      dialogOpen:false,
      resultOpen:false,
      answers:Array(15).fill(null),
      questions:[
        {title:"我感到学习或工作的压力很大"},
        {title:"我感到身体容易疲劳"},
        {title:"我感到注意力难以集中"},
        {title:"我总是担心一些可能不会发生的事情"},
        {title:"我经常感到紧张难以放松"},
        {title:"我容易情绪失控、发脾气"},
        {title:"我晚上难以入睡或睡眠质量差"},
        {title:"我感到没有动力做事"},
        {title:"我感到心慌或胸闷"},
        {title:"我对未来感到迷茫或焦虑"},
        {title:"我时常觉得疲惫不堪"},
        {title:"我觉得压力难以承受"},
        {title:"我对原本喜欢的事情失去兴趣"},
        {title:"我经常担心自己的学习或工作表现"},
        {title:"我觉得社会、人际或家庭压力很大"}
      ],
      scoreTotal:0,
      stressLevel:"",
      suggestion:"",
      userId:null,
      lastScore:"-",
      lastLevel:"-",
      surveyList:[],
      loading:false,
      dialogVisible:false,
      selectedSurvey:null,
    }
  },
  computed:{
    parsedAnswers(){
      if(!this.selectedSurvey||!this.selectedSurvey.answers) return [];
      let arr=[];
      try{arr=JSON.parse(this.selectedSurvey.answers);}catch{return[];}
      return arr.map((ans,idx)=>({
        question:this.questions[idx]?.title||`问题${idx+1}`,
        answer:["从不","偶尔","有时","经常","总是"][ans]||"未知"
      }));
    }
  },
  async created(){
    const res=await getUserProfile();
    this.userId=res.data.userId;
    await this.loadSurveyData();
    await this.loadSurveyList();
  },
  methods:{
    getGradientColor(score){
      if(score==="-"||score===null) return "linear-gradient(135deg, #6EC6FF, #4B8BFF)";
      if(score<20) return "linear-gradient(135deg, #67C23A, #85D391)";
      if(score<40) return "linear-gradient(135deg, #E6A23C, #F5C16C)";
      return "linear-gradient(135deg, #F56C6C, #F7999B)";
    },
    openSurveyDialog(){ this.dialogOpen=true; this.answers=Array(15).fill(null); },
    async loadSurveyData(){
      const res=await listSurvey({userId:this.userId});
      const rows=(res.rows||[]).sort((a,b)=>new Date(a.createTime)-new Date(b.createTime));
      if(rows.length>0){
        const last=rows[rows.length-1];
        this.lastScore=last.scoreTotal;
        this.lastLevel=last.scoreTotal<20?"压力很低":last.scoreTotal<40?"中等压力":"高压力";
      }
    },
    async loadSurveyList(){
      this.loading=true;
      try{
        const res=await listSurvey({userId:this.userId});
        this.surveyList=(res.rows||[]).sort((a,b)=>new Date(b.createTime)-new Date(a.createTime))
          .map(item=>({...item,level:item.scoreTotal<20?'压力很低':item.scoreTotal<40?'中等压力':'高压力'}));
      }finally{this.loading=false;}
    },
    submitSurvey(){
      if(this.answers.includes(null)){ return this.$modal.msgError("请完成全部题目再提交"); }
      this.scoreTotal=this.answers.reduce((a,b)=>a+b,0);
      this.stressLevel=this.scoreTotal<20?"压力很低":this.scoreTotal<40?"中等压力":"高压力";
      this.suggestion=this.scoreTotal<20?"当前压力管理很好，请保持积极状态。":this.scoreTotal<40?"压力已影响生活，建议运动、放松和沟通。":"压力过高，请及时休息或寻求心理支持。";
      addSurvey({userId:this.userId,scoreTotal:this.scoreTotal,answers:JSON.stringify(this.answers)})
        .then(()=>{this.dialogOpen=false; this.resultOpen=true; this.loadSurveyData(); this.loadSurveyList();});
    },
    handleRowClick(row){ this.selectedSurvey=row; this.dialogVisible=true; }
  }
}
</script>

<style scoped>
.stress-container{ padding:20px; background:#f7f9ff; min-height:100vh; }

/* 最近测评卡片居中样式 */
.stress-card-center {
  text-align: center;
  color: #fff;
  padding: 30px 20px;
  border-radius: 20px;
}

/* 分层文字大小 */
.stress-card-center .result-title { font-size: 22px; font-weight: 600; margin-bottom: 12px; }
.stress-card-center .result-score { font-size: 48px; font-weight: 700; margin: 12px 0; }
.stress-card-center .result-level { font-size: 20px; font-weight: 500; margin-bottom: 16px; }

/* 按钮 */
.stress-card-center .btn-group { display: flex; justify-content: center; }
.contrast-btn {
  color: #fff;
  background: rgba(0,0,0,0.25);
  border: none;
  font-weight: 600;
  font-size: 18px;
  padding: 10px 28px;
  border-radius: 16px;
  cursor: pointer;
  box-shadow: 0 6px 15px rgba(0,0,0,0.1);
  transition: transform 0.2s, opacity 0.2s, box-shadow 0.2s;
}
.contrast-btn:hover { transform: scale(1.05); opacity: 0.9; box-shadow: 0 8px 18px rgba(0,0,0,0.15); }

.stress-card{
  border-radius:16px;
  box-shadow:0 8px 20px rgba(0,0,0,0.08);
  padding:20px;
  background:#fff;
  transition:transform 0.25s;
  margin-bottom:16px;
}
.stress-card:hover{ transform:translateY(-4px); }

/* 历史压力报告标题居中 */
.card-title{
  font-size:20px;
  font-weight:600;
  margin-bottom:12px;
  color:#2c3e50;
  text-align: center;
}
.table-wrapper{ width:100%; }

.question-block{
  border-radius:10px;
  border:1px solid #e6e6e6;
  padding:16px;
  margin-bottom:16px;
  background:#fafafa;
  transition: all 0.25s;
}
.question-block:hover{ box-shadow:none; }
</style>
