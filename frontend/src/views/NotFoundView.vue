<template>
  <div class="container not-found-page">
    <div class="not-found-art" aria-hidden="true">
      <span class="not-found-number">4</span><span class="not-found-whale">🐋</span><span class="not-found-number">4</span>
    </div>
    <p class="eyebrow centered"><span></span> LOST AT SEA <span></span></p>
    <h1>这一页，沉入了墨海。</h1>
    <p>你寻找的页面可能已经离开，或者从未在这里停泊。不如回到首页，继续读一篇好文章。</p>
    <div class="not-found-actions">
      <RouterLink to="/" class="btn btn-primary">回到首页</RouterLink>
      <RouterLink to="/articles" class="btn btn-outline">逛逛文章</RouterLink>
    </div>
  </div>
</template>
