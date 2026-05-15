<template>
  <div class="statistics">
    <h3>课程统计信息</h3>
    
    <el-row :gutter="20" style="margin-bottom: 30px;">
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-title">总课程数</div>
          <div class="stat-value">{{ statistics.length }}</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-title">总容量</div>
          <div class="stat-value">{{ totalCapacity }}</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-title">已选名额</div>
          <div class="stat-value" style="color: #67C23A;">{{ totalEnrolled }}</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-title">候补人数</div>
          <div class="stat-value" style="color: #E6A23C;">{{ totalWaitlist }}</div>
        </el-card>
      </el-col>
    </el-row>
    
    <h4>各课程详情</h4>
    <el-table :data="statistics" style="width: 100%" border>
      <el-table-column prop="courseId" label="课程ID" width="100"></el-table-column>
      <el-table-column prop="courseName" label="课程名称" width="150"></el-table-column>
      <el-table-column prop="capacity" label="总容量" width="100"></el-table-column>
      <el-table-column prop="remaining" label="剩余名额" width="100">
        <template slot-scope="scope">
          <el-tag :type="scope.row.remaining > 0 ? 'success' : 'danger'">
            {{ scope.row.remaining }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="已选比例" width="150">
        <template slot-scope="scope">
          <el-progress :percentage="Math.round((scope.row.capacity - scope.row.remaining) / scope.row.capacity * 100)"></el-progress>
        </template>
      </el-table-column>
      <el-table-column prop="waitlistCount" label="候补人数" width="120">
        <template slot-scope="scope">
          <el-tag :type="scope.row.waitlistCount > 0 ? 'warning' : 'info'">
            {{ scope.row.waitlistCount }}
          </el-tag>
        </template>
      </el-table-column>
    </el-table>
    
    <h4 style="margin-top: 30px;">学生今日选课统计</h4>
    <el-table :data="studentDailyStats" style="width: 100%" border>
      <el-table-column prop="studentId" label="学生ID" width="100"></el-table-column>
      <el-table-column prop="studentName" label="学生姓名" width="120"></el-table-column>
      <el-table-column prop="grade" label="年级" width="100"></el-table-column>
      <el-table-column prop="major" label="专业" width="150"></el-table-column>
      <el-table-column label="今日选课次数" width="150" align="center">
        <template slot-scope="scope">
          <el-progress 
            :percentage="Math.round(scope.row.dailyCount / 5 * 100)"
            :format="() => `${scope.row.dailyCount}/5">
          </el-progress>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="120" align="center">
        <template slot-scope="scope">
          <el-tag :type="scope.row.dailyCount >= 5 ? 'danger' : 'success'" size="small">
            {{ scope.row.dailyCount >= 5 ? '已达上限' : '正常' }}
          </el-tag>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script>
export default {
  name: 'Statistics',
  data() {
    return {
      statistics: [],
      students: [],
      studentDailyStats: []
    }
  },
  computed: {
    totalCapacity() {
      return this.statistics.reduce((sum, s) => sum + s.capacity, 0)
    },
    totalEnrolled() {
      return this.statistics.reduce((sum, s) => sum + (s.capacity - s.remaining), 0)
    },
    totalWaitlist() {
      return this.statistics.reduce((sum, s) => sum + s.waitlistCount, 0)
    }
  },
  mounted() {
    console.log('Statistics component mounted')
    this.loadStatistics()
    this.loadStudents()
  },
  methods: {
    loadStudents() {
      this.$http.get('/api/student/list')
        .then(res => {
          if (res.data.code === 200) {
            this.students = res.data.data
            this.loadAllStudentDailyStats()
          }
        })
    },
    async loadAllStudentDailyStats() {
      const stats = []
      for (const student of this.students) {
        try {
          const res = await this.$http.get(`/api/student/${student.studentId}/daily-count`)
          if (res.data.code === 200) {
            stats.push({
              studentId: student.studentId,
              studentName: student.name,
              grade: student.grade,
              major: student.major,
              dailyCount: res.data.data || 0
            })
          }
        } catch (err) {
          console.error(`加载学生 ${student.studentId} 统计失败:`, err)
        }
      }
      this.studentDailyStats = stats.sort((a, b) => b.dailyCount - a.dailyCount)
    },
    loadStatistics() {
      console.log('Loading statistics...')
      this.$http.get('/api/course/statistics')
        .then(res => {
          console.log('Statistics response:', res.data)
          if (res.data.code === 200) {
            this.statistics = res.data.data
            console.log('Statistics data:', this.statistics)
          } else {
            console.error('API error:', res.data.message)
            this.$message.error(res.data.message || '加载统计信息失败')
          }
        })
        .catch(err => {
          console.error('Load statistics error:', err)
          this.$message.error('加载统计信息失败: ' + err.message)
        })
    }
  }
}
</script>

<style scoped>
.statistics {
  padding: 20px;
}
h3, h4 {
  margin-bottom: 20px;
  color: #333;
}
.stat-card {
  text-align: center;
}
.stat-title {
  font-size: 14px;
  color: #666;
  margin-bottom: 10px;
}
.stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #409EFF;
}
</style>
