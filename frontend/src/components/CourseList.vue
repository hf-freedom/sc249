<template>
  <div class="course-list">
    <h3>课程列表</h3>
    <el-table :data="courses" style="width: 100%" border>
      <el-table-column prop="courseId" label="课程ID" width="100"></el-table-column>
      <el-table-column prop="courseName" label="课程名称" width="150"></el-table-column>
      <el-table-column prop="teacherName" label="授课教师" width="120"></el-table-column>
      <el-table-column prop="capacity" label="总容量" width="80"></el-table-column>
      <el-table-column prop="remainingCapacity" label="剩余名额" width="100">
        <template slot-scope="scope">
          <el-tag :type="scope.row.remainingCapacity > 0 ? 'success' : 'danger'">
            {{ scope.row.remainingCapacity }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="credits" label="学分" width="80"></el-table-column>
      <el-table-column prop="timeSlot" label="上课时间" width="120"></el-table-column>
      <el-table-column prop="location" label="上课地点" width="120"></el-table-column>
      <el-table-column label="先修课程" width="150">
        <template slot-scope="scope">
          {{ scope.row.prerequisites && scope.row.prerequisites.length > 0 ? scope.row.prerequisites.join(', ') : '无' }}
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script>
export default {
  name: 'CourseList',
  data() {
    return {
      courses: []
    }
  },
  mounted() {
    this.loadCourses()
  },
  methods: {
    loadCourses() {
      this.$http.get('/api/course/list')
        .then(res => {
          if (res.data.code === 200) {
            this.courses = res.data.data
          }
        })
        .catch(err => {
          this.$message.error('加载课程失败')
        })
    }
  }
}
</script>

<style scoped>
.course-list {
  padding: 20px;
}
h3 {
  margin-bottom: 20px;
  color: #333;
}
</style>
