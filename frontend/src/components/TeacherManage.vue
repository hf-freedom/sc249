<template>
  <div class="teacher-manage">
    <h3>教师管理 - 调整课程容量</h3>
    
    <el-table :data="courses" style="width: 100%" border>
      <el-table-column prop="courseId" label="课程ID" width="100"></el-table-column>
      <el-table-column prop="courseName" label="课程名称" width="150"></el-table-column>
      <el-table-column prop="teacherName" label="教师" width="100"></el-table-column>
      <el-table-column prop="capacity" label="当前容量" width="100"></el-table-column>
      <el-table-column prop="remainingCapacity" label="剩余名额" width="100"></el-table-column>
      <el-table-column label="候补人数" width="100">
        <template slot-scope="scope">
          {{ getWaitlistCount(scope.row.courseId) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="250">
        <template slot-scope="scope">
          <el-input-number
            v-model="scope.row.newCapacity"
            :min="getEnrolledCount(scope.row.courseId)"
            :max="200"
            size="small"
            style="width: 120px; margin-right: 10px;">
          </el-input-number>
          <el-button
            size="small"
            type="primary"
            @click="adjustCapacity(scope.row)">
            调整容量
          </el-button>
        </template>
      </el-table-column>
    </el-table>
    
    <h4 style="margin-top: 30px;">候补队列详情 (按优先级排序)</h4>
    <el-table :data="sortedWaitlist" style="width: 100%" border>
      <el-table-column prop="courseId" label="课程ID" width="80"></el-table-column>
      <el-table-column label="课程名称" width="120">
        <template slot-scope="scope">
          {{ getCourseName(scope.row.courseId) }}
        </template>
      </el-table-column>
      <el-table-column prop="studentId" label="学生ID" width="80"></el-table-column>
      <el-table-column label="学生姓名" width="80">
        <template slot-scope="scope">
          {{ getStudentName(scope.row.studentId) }}
        </template>
      </el-table-column>
      <el-table-column label="年级" width="80" align="center">
        <template slot-scope="scope">
          {{ getStudentGrade(scope.row.studentId) }}级
        </template>
      </el-table-column>
      <el-table-column label="专业" width="120">
        <template slot-scope="scope">
          {{ getStudentMajor(scope.row.studentId) }}
        </template>
      </el-table-column>
      <el-table-column label="优先级" width="90" align="center">
        <template slot-scope="scope">
          <el-tag type="success" size="small">{{ scope.row.priorityScore }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="submitTime" label="提交时间" width="180"></el-table-column>
    </el-table>
  </div>
</template>

<script>
export default {
  name: 'TeacherManage',
  data() {
    return {
      courses: [],
      students: [],
      waitlistDetails: [],
      statistics: []
    }
  },
  computed: {
    sortedWaitlist() {
      return [...this.waitlistDetails].sort((a, b) => {
        if (b.priorityScore !== a.priorityScore) {
          return b.priorityScore - a.priorityScore
        }
        return new Date(a.submitTime) - new Date(b.submitTime)
      })
    }
  },
  mounted() {
    this.loadStudents()
    this.loadCourses()
  },
  methods: {
    loadStudents() {
      this.$http.get('/api/student/list')
        .then(res => {
          if (res.data.code === 200) {
            this.students = res.data.data
          }
        })
    },
    getStudentName(studentId) {
      const student = this.students.find(s => s.studentId === studentId)
      return student ? student.name : '-'
    },
    getStudentGrade(studentId) {
      const student = this.students.find(s => s.studentId === studentId)
      return student ? student.grade : '-'
    },
    getStudentMajor(studentId) {
      const student = this.students.find(s => s.studentId === studentId)
      return student ? student.major : '-'
    },
    loadCourses() {
      this.$http.get('/api/course/list')
        .then(res => {
          console.log('Courses response:', res.data)
          if (res.data.code === 200) {
            this.courses = res.data.data.map(c => ({
              ...c,
              newCapacity: c.capacity
            }))
            this.loadStatistics()
          }
        })
        .catch(err => {
          console.error('Load courses error:', err)
          this.$message.error('加载课程失败')
        })
    },
    loadStatistics() {
      this.$http.get('/api/course/statistics')
        .then(res => {
          console.log('Statistics response:', res.data)
          if (res.data.code === 200) {
            this.statistics = res.data.data
            this.loadAllWaitlists()
          }
        })
        .catch(err => {
          console.error('Load statistics error:', err)
          this.$message.error('加载统计信息失败')
        })
    },
    getWaitlistCount(courseId) {
      const stat = this.statistics.find(s => s.courseId === courseId)
      return stat ? stat.waitlistCount : 0
    },
    getEnrolledCount(courseId) {
      const course = this.courses.find(c => c.courseId === courseId)
      return course ? course.capacity - course.remainingCapacity : 0
    },
    adjustCapacity(course) {
      this.$http.post('/api/teacher/adjust-capacity', null, {
        params: {
          courseId: course.courseId,
          newCapacity: course.newCapacity
        }
      })
      .then(res => {
        if (res.data.code === 200) {
          this.$message.success('容量调整成功，候补队列已自动处理')
          this.loadCourses()
          this.loadStatistics()
        } else {
          this.$message.error(res.data.message)
        }
      })
      .catch(err => {
        this.$message.error('调整失败')
      })
    },
    loadAllWaitlists() {
      this.waitlistDetails = []
      this.courses.forEach(course => {
        this.$http.get(`/api/course/waitlist/${course.courseId}`)
          .then(res => {
            if (res.data.code === 200) {
              this.waitlistDetails = [...this.waitlistDetails, ...res.data.data]
            }
          })
      })
    },
    getCourseName(courseId) {
      const course = this.courses.find(c => c.courseId === courseId)
      return course ? course.courseName : courseId
    }
  }
}
</script>

<style scoped>
.teacher-manage {
  padding: 20px;
}
h3, h4 {
  margin-bottom: 20px;
  color: #333;
}
</style>
