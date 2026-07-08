<template>
  <main class="simple-page">
    <section>
      <p class="eyebrow">Hospital Portal</p>
      <h1>医院信息管理系统</h1>
      <p>面向患者、医生、药师和管理员的综合演示系统。</p>
      <div class="actions">
        <el-button type="primary" @click="$router.push('/login')">登录系统</el-button>
        <el-button @click="$router.push('/register/patient')">患者注册</el-button>
      </div>
    </section>
  </main>
</template>
