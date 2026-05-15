<template>
  <div class="student-selection">
    <h3>学生选课</h3>
    
    <el-row :gutter="20" style="margin-bottom: 20px;">
      <el-col :span="12">
        <span style="margin-right: 10px;">选择学生:</span>
        <el-select v-model="selectedStudent" placeholder="请选择学生" @change="onStudentChange" style="width: 350px;">
          <el-option
            v-for="student in students"
            :key="student.studentId"
            :value="student">
            <span style="display: inline-block; width: 60px;">{{ student.grade }}级</span>
            <span style="display: inline-block; width: 100px;">{{ student.major }}</span>
            <span style="display: inline-block; width: 60px;">{{ student.name }}</span>
            <span style="color: #999;">({{ student.studentId }})</span>
          </el-option>
        </el-select>
      </el-col>
    </el-row>
    
    <el-alert v-if="selectedStudent" :title="studentInfoText" type="info" :closable="false" style="margin-bottom: 20px;">
      <div slot="default">
        <div style="margin-bottom: 8px;">
          <strong>已完成课程：</strong>
          <span v-if="selectedStudent.completedCourses && selectedStudent.completedCourses.length > 0">
            <el-tag v-for="courseId in selectedStudent.completedCourses" :key="courseId" size="mini" style="margin-left: 5px;">
              {{ getCourseName(courseId) }} ({{ courseId }})
            </el-tag>
          </span>
          <span v-else style="color: #909399;">暂无已完成课程</span>
        </div>
        <div>
          优先级计算: 年级越高(数值越小)优先级越高，计算机科学专业额外加50分，软件工程专业额外加40分
        </div>
      </div>
    </el-alert>
    
    <el-row :gutter="20" style="margin-bottom: 20px;" v-if="selectedStudent">
      <el-col :span="6">
        <el-card shadow="hover" :body-style="{ padding: '15px' }">
          <div style="text-align: center;">
            <div style="font-size: 28px; font-weight: bold; color: #409EFF;">
              {{ dailySelectCount }}
            </div>
            <div style="color: #909399; margin-top: 5px;">今日选课次数</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" :body-style="{ padding: '15px' }">
          <div style="text-align: center;">
            <div style="font-size: 28px; font-weight: bold; color: #67C23A;">
              5
            </div>
            <div style="color: #909399; margin-top: 5px;">每日选课上限</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" :body-style="{ padding: '15px' }">
          <div style="text-align: center;">
            <div style="font-size: 28px; font-weight: bold;" :style="{ color: remainingSelectCount > 0 ? '#E6A23C' : '#F56C6C' }">
              {{ remainingSelectCount }}
            </div>
            <div style="color: #909399; margin-top: 5px;">剩余可选次数</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" :body-style="{ padding: '15px' }">
          <div style="text-align: center;">
            <el-tag :type="remainingSelectCount > 0 ? 'success' : 'danger'" size="medium">
              {{ remainingSelectCount > 0 ? '可以选课' : '今日已达上限' }}
            </el-tag>
            <div style="color: #909399; margin-top: 10px;">当前状态</div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    
    <el-tabs v-model="activeTab">
      <el-tab-pane label="可选课程" name="courses">
        <el-table :data="coursesWithPrereqCheck" style="width: 100%" border>
          <el-table-column prop="courseId" label="课程ID" width="80"></el-table-column>
          <el-table-column prop="courseName" label="课程名称" width="120"></el-table-column>
          <el-table-column prop="teacherName" label="教师" width="100"></el-table-column>
          <el-table-column prop="remainingCapacity" label="剩余名额" width="100">
            <template slot-scope="scope">
              <el-tag :type="scope.row.remainingCapacity > 0 ? 'success' : 'warning'">
                {{ scope.row.remainingCapacity }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="时间" width="140">
            <template slot-scope="scope">
              <div>
                <span>{{ scope.row.timeSlot }}</span>
                <el-tag 
                  v-if="hasTimeConflict(scope.row)" 
                  type="danger" 
                  size="mini" 
                  style="margin-left: 5px;"
                  :tooltip="'与已选课程冲突: ' + getConflictCourseName(scope.row)">
                  冲突
                </el-tag>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="先修课要求" min-width="180">
            <template slot-scope="scope">
              <div v-if="scope.row.prerequisites && scope.row.prerequisites.length > 0">
                <div v-for="prereqId in scope.row.prerequisites" :key="prereqId" style="margin-bottom: 4px;">
                  <el-tag :type="isPrerequisiteCompleted(prereqId) ? 'success' : 'danger'" size="mini">
                    {{ getCourseName(prereqId) }} ({{ prereqId }})
                    <span v-if="isPrerequisiteCompleted(prereqId)"> ✓</span>
                    <span v-else> ✗</span>
                  </el-tag>
                </div>
              </div>
              <el-tag v-else type="info" size="mini">无先修课要求</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="160">
            <template slot-scope="scope">
              <el-tooltip :content="getSelectButtonTooltip(scope.row)" placement="top" :disabled="!getSelectButtonTooltip(scope.row)">
                <el-button
                  size="mini"
                  :type="getSelectButtonType(scope.row)"
                  :disabled="!selectedStudent || !canSelectCourse(scope.row)"
                  @click="selectCourse(scope.row)">
                  {{ getSelectButtonText(scope.row) }}
                </el-button>
              </el-tooltip>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
      
      <el-tab-pane label="已选课程" name="selected">
        <el-table :data="selectedCourses" style="width: 100%" border>
          <el-table-column prop="courseId" label="课程ID" width="80"></el-table-column>
          <el-table-column prop="courseName" label="课程名称" width="150"></el-table-column>
          <el-table-column prop="teacherName" label="教师" width="100"></el-table-column>
          <el-table-column prop="timeSlot" label="时间" width="100"></el-table-column>
          <el-table-column label="操作" width="120">
            <template slot-scope="scope">
              <el-button
                size="mini"
                type="danger"
                @click="cancelCourse(scope.row)">
                退课
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
      
      <el-tab-pane label="选课请求" name="requests">
        <el-table :data="sortedRequests" style="width: 100%" border>
          <el-table-column prop="requestId" label="请求ID" width="150"></el-table-column>
          <el-table-column prop="courseId" label="课程ID" width="80"></el-table-column>
          <el-table-column label="课程名称" width="120">
            <template slot-scope="scope">
              {{ getCourseName(scope.row.courseId) }}
            </template>
          </el-table-column>
          <el-table-column label="优先级" width="100" align="center">
            <template slot-scope="scope">
              <el-tag type="success" size="small">{{ scope.row.priorityScore }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="status" label="状态" width="100">
            <template slot-scope="scope">
              <el-tag :type="getStatusType(scope.row.status)">
                {{ getStatusText(scope.row.status) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="submitTime" label="提交时间" width="180"></el-table-column>
        </el-table>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script>
export default {
  name: 'StudentSelection',
  data() {
    return {
      students: [],
      courses: [],
      selectedStudent: null,
      selectedCourses: [],
      requests: [],
      activeTab: 'courses',
      dailySelectCount: 0,
      dailyLimit: 5
    }
  },
  computed: {
    studentInfoText() {
      if (!this.selectedStudent) return ''
      const priorityScore = this.calculatePriorityScore(this.selectedStudent)
      return `当前学生: ${this.selectedStudent.name} (${this.selectedStudent.grade}级, ${this.selectedStudent.major}) - 优先级分数: ${priorityScore}`
    },
    remainingSelectCount() {
      return Math.max(0, this.dailyLimit - this.dailySelectCount)
    },
    sortedRequests() {
      return [...this.requests].sort((a, b) => {
        if (b.priorityScore !== a.priorityScore) {
          return b.priorityScore - a.priorityScore
        }
        return new Date(a.submitTime) - new Date(b.submitTime)
      })
    },
    coursesWithPrereqCheck() {
      return this.courses.map(course => ({
        ...course,
        _prereqStatus: this.getPrerequisiteStatus(course)
      }))
    }
  },
  mounted() {
    this.loadStudents()
    this.loadCourses()
  },
  methods: {
    isPrerequisiteCompleted(prereqId) {
      if (!this.selectedStudent) return false
      return this.selectedStudent.completedCourses && 
             this.selectedStudent.completedCourses.includes(prereqId)
    },
    getPrerequisiteStatus(course) {
      if (!course.prerequisites || course.prerequisites.length === 0) {
        return { allCompleted: true, missing: [] }
      }
      const missing = course.prerequisites.filter(id => !this.isPrerequisiteCompleted(id))
      return {
        allCompleted: missing.length === 0,
        missing: missing
      }
    },
    hasTimeConflict(course) {
      if (!this.selectedStudent) return false
      return this.selectedCourses.some(c => c.timeSlot === course.timeSlot && c.courseId !== course.courseId)
    },
    getConflictCourseName(course) {
      if (!this.selectedStudent) return ''
      const conflictCourse = this.selectedCourses.find(c => c.timeSlot === course.timeSlot && c.courseId !== course.courseId)
      return conflictCourse ? conflictCourse.courseName : ''
    },
    getCourseBlockReason(course) {
      if (!this.selectedStudent) {
        return { blocked: false, reason: '' }
      }
      if (this.remainingSelectCount <= 0) {
        return { blocked: true, reason: `今日选课次数已达上限(${this.dailyLimit}次)` }
      }
      if (this.selectedCourses.some(c => c.courseId === course.courseId)) {
        return { blocked: true, reason: '已选择该课程' }
      }
      if (this.hasTimeConflict(course)) {
        const conflictName = this.getConflictCourseName(course)
        return { blocked: true, reason: `时间冲突: 与"${conflictName}"(${course.timeSlot})冲突` }
      }
      const prereqStatus = this.getPrerequisiteStatus(course)
      if (!prereqStatus.allCompleted) {
        const missingNames = prereqStatus.missing.map(id => this.getCourseName(id)).join(', ')
        return { blocked: true, reason: `未完成先修课: ${missingNames}` }
      }
      return { blocked: false, reason: '' }
    },
    canSelectCourse(course) {
      if (!this.selectedStudent) return false
      return !this.getCourseBlockReason(course).blocked
    },
    getSelectButtonText(course) {
      if (!this.selectedStudent) {
        return '请选择学生'
      }
      const blockInfo = this.getCourseBlockReason(course)
      if (blockInfo.blocked) {
        if (blockInfo.reason.includes('已选择')) {
          return '已选'
        }
        if (blockInfo.reason.includes('时间冲突')) {
          return '时间冲突'
        }
        if (blockInfo.reason.includes('先修课')) {
          return '先修课未完成'
        }
        return '不可选'
      }
      return '选课'
    },
    getSelectButtonType(course) {
      if (!this.selectedStudent) {
        return 'info'
      }
      const blockInfo = this.getCourseBlockReason(course)
      if (blockInfo.blocked) {
        if (blockInfo.reason.includes('已选择')) {
          return 'success'
        }
        if (blockInfo.reason.includes('时间冲突')) {
          return 'danger'
        }
        if (blockInfo.reason.includes('先修课')) {
          return 'warning'
        }
        return 'info'
      }
      return 'primary'
    },
    getSelectButtonTooltip(course) {
      if (!this.selectedStudent) {
        return '请先选择学生'
      }
      const blockInfo = this.getCourseBlockReason(course)
      if (blockInfo.blocked) {
        return blockInfo.reason
      }
      return '点击选择该课程'
    },
    calculatePriorityScore(student) {
      let score = 0
      score += (2025 - student.grade) * 100
      if (student.major === '计算机科学') {
        score += 50
      } else if (student.major === '软件工程') {
        score += 40
      }
      return score
    },
    loadStudents() {
      this.$http.get('/api/student/list')
        .then(res => {
          if (res.data.code === 200) {
            this.students = res.data.data.sort((a, b) => {
              const scoreA = this.calculatePriorityScore(a)
              const scoreB = this.calculatePriorityScore(b)
              if (scoreB !== scoreA) {
                return scoreB - scoreA
              }
              return a.name.localeCompare(b.name)
            })
          }
        })
    },
    loadCourses() {
      this.$http.get('/api/course/list')
        .then(res => {
          if (res.data.code === 200) {
            this.courses = res.data.data
          }
        })
    },
    onStudentChange() {
      if (this.selectedStudent) {
        this.loadSelectedCourses()
        this.loadRequests()
        this.loadDailySelectCount()
      } else {
        this.dailySelectCount = 0
      }
    },
    loadDailySelectCount() {
      this.$http.get(`/api/student/${this.selectedStudent.studentId}/daily-count`)
        .then(res => {
          if (res.data.code === 200) {
            this.dailySelectCount = res.data.data || 0
          }
        })
        .catch(err => {
          console.error('加载每日选课次数失败:', err)
        })
    },
    loadSelectedCourses() {
      this.$http.get(`/api/student/${this.selectedStudent.studentId}/courses`)
        .then(res => {
          if (res.data.code === 200) {
            this.selectedCourses = res.data.data.map(sc => {
              const course = this.courses.find(c => c.courseId === sc.courseId)
              return { ...sc, ...course }
            })
          }
        })
    },
    loadRequests() {
      this.$http.get(`/api/student/${this.selectedStudent.studentId}/requests`)
        .then(res => {
          if (res.data.code === 200) {
            this.requests = res.data.data
          }
        })
    },
    selectCourse(course) {
      const blockInfo = this.getCourseBlockReason(course)
      if (blockInfo.blocked) {
        this.$notify.error({
          title: '选课被拒绝',
          message: `课程 "${course.courseName}" 无法选择: ${blockInfo.reason}`,
          duration: 5000
        })
        return
      }
      
      this.$http.post('/api/student/select', null, {
        params: {
          studentId: this.selectedStudent.studentId,
          courseId: course.courseId
        }
      })
      .then(res => {
        if (res.data.code === 200) {
          this.$notify.success({
            title: '选课成功',
            message: res.data.message,
            duration: 3000
          })
          this.loadCourses()
          this.loadSelectedCourses()
          this.loadRequests()
          this.loadDailySelectCount()
        } else {
          this.$notify.error({
            title: '选课失败',
            message: res.data.message,
            duration: 5000
          })
        }
      })
      .catch(err => {
        this.$message.error('选课失败')
      })
    },
    cancelCourse(course) {
      this.$confirm(`确认退出课程 "${course.courseName}" 吗?`, '退课确认', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.$http.post('/api/student/cancel', null, {
          params: {
            studentId: this.selectedStudent.studentId,
            courseId: course.courseId
          }
        })
        .then(res => {
          if (res.data.code === 200) {
            this.$notify.success({
              title: '退课成功',
              message: res.data.message,
              duration: 3000
            })
            this.loadCourses()
            this.loadSelectedCourses()
            this.loadRequests()
          } else {
            this.$notify.error({
              title: '退课失败',
              message: res.data.message,
              duration: 5000
            })
          }
        })
      })
    },
    getCourseName(courseId) {
      const course = this.courses.find(c => c.courseId === courseId)
      return course ? course.courseName : courseId
    },
    getStatusType(status) {
      const types = {
        'SUCCESS': 'success',
        'WAITLIST': 'warning',
        'FAILED': 'danger',
        'CANCELLED': 'info',
        'TIMEOUT': 'info'
      }
      return types[status] || ''
    },
    getStatusText(status) {
      const texts = {
        'SUCCESS': '成功',
        'WAITLIST': '候补',
        'FAILED': '失败',
        'CANCELLED': '已取消',
        'TIMEOUT': '超时',
        'PENDING': '处理中'
      }
      return texts[status] || status
    }
  }
}
</script>

<style scoped>
.student-selection {
  padding: 20px;
}
h3 {
  margin-bottom: 20px;
  color: #333;
}
</style>
