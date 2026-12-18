<template>
  <div class="home">

    <div class="glow-layer" aria-hidden="true">
      <span v-for="(f, i) in fireflies" :key="i" class="glow"
            :style="{ left: f.x + '%', top: f.y + '%',
                      width: f.s + 'px', height: f.s + 'px',
                      animationDuration: f.dur + 's', animationDelay: f.delay + 's' }"></span>
    </div>

        <div class="welcome">
          <div class="welcome-hi"><span class="wave">✿</span></div>
          <div class="welcome-hi">嗨，欢迎 </div>
          <div class="welcome-line"></div>
          <p class="welcome-sub">很高兴在这里遇见你<br>随便坐，慢慢看</p>
        </div>


    <div class="stage">
      <img src="/tree.png" class="tree-photo" alt="" />

      <div class="lemon lemon-1" :class="{ falling: falling === 'article' }"
           @click="pick('article', '/article/list')">
        <span class="emoji">🍋</span><span class="name">文章</span>
      </div>
      <div class="lemon lemon-2" :class="{ falling: falling === 'message' }"
           @click="pick('message', '/message')">
        <span class="emoji">🍋</span><span class="name">留言</span>
      </div>
      <div class="lemon lemon-3" :class="{ falling: falling === 'experience' }"
           @click="pick('experience', '/experience')">
        <span class="emoji">🍋</span><span class="name">岁月足迹</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
const router = useRouter()

const falling = ref('')
const fireflies = Array.from({ length: 24 }, (_, i) => ({
  x: (i * 37 + 11) % 96,
  y: (i * 53 + 7) % 92,
  s: 3 + (i % 4) * 2,
  dur: 5 + (i % 6) * 1.2,
  delay: (i % 8) * 0.7
}))

function pick(which, path) {
  if (falling.value) return
  falling.value = which
  if (which === 'experience') sessionStorage.setItem('playIntro', '1')
  setTimeout(() => router.push(path), 900)
}
</script>

<style scoped>
.home {
  position: relative;
  min-height: 100vh;
  background: radial-gradient(ellipse at 50% 30%, #fffde7 0%, #f7fee7 45%, #dcfce7 100%);
  overflow: hidden;
  display: flex; align-items: center; justify-content: center;
  font-family: inherit;
}


.glow-layer { position: absolute; inset: 0; pointer-events: none; }
.glow {
  position: absolute; border-radius: 50%;
  background: radial-gradient(circle, rgba(255,235,150,.95), rgba(255,235,150,0) 70%);
  box-shadow: 0 0 10px 2px rgba(255,220,110,.45);
  animation: floatGlow linear infinite;
}
@keyframes floatGlow {
  0%   { transform: translateY(0);     opacity: 0; }
  25%  { opacity: .85; }
  75%  { opacity: .85; }
  100% { transform: translateY(-70px); opacity: 0; }
}

.stage {
  position: relative;
  left: 50px;

  animation: rise 1s ease-out both, breathe 7s ease-in-out 1s infinite;
}

.tree-photo {
  height: 82vh;
  width: auto;
  max-width: 92vw;
  object-fit: contain;

  display: block;
  filter: drop-shadow(0 18px 30px rgba(64, 87, 26, .18));
}
@keyframes rise    { from { opacity: 0; transform: translateY(30px); } to { opacity: 1; transform: none; } }
@keyframes breathe { 0%,100% { transform: translateY(0); } 50% { transform: translateY(-10px); } }


.lemon {
  position: absolute;
  display: flex; flex-direction: column; align-items: center;
  cursor: pointer; z-index: 5;
  animation: pop .7s cubic-bezier(.2,1.6,.5,1) both, sway 3.2s ease-in-out .7s infinite;
  transition: transform .2s, filter .2s;
}
.lemon .emoji { font-size: 46px; line-height: 1; }
.lemon .name { margin-top: 4px; font-size: 12px; color: #713f12;
               background: rgba(255,255,255,.85); padding: 2px 10px; border-radius: 999px;
               box-shadow: 0 2px 6px rgba(0,0,0,.12); }


.lemon-1 { left: 20%; top: 30%; animation-delay: .15s, 1.0s; }
.lemon-2 { left: 47%; top: 20%; animation-delay: .35s, 1.5s; }
.lemon-3 { left: 73%; top: 32%; animation-delay: .55s, 2.0s; }

.lemon:hover {
  animation: none;
  transform: scale(1.55) rotate(-6deg);
  filter: drop-shadow(0 0 22px rgba(250, 204, 21, 1)) drop-shadow(0 8px 12px rgba(0,0,0,.3));
  z-index: 10;
}
.lemon.falling {
  animation: lemonFall .95s cubic-bezier(.45,.05,.75,.4) forwards !important;
  pointer-events: none;
}
@keyframes pop       { from { transform: scale(0); } to { transform: scale(1); } }
@keyframes sway      { 0%,100% { transform: rotate(-4deg) translateY(0); } 50% { transform: rotate(4deg) translateY(-6px); } }
@keyframes lemonFall {
  0%   { transform: translateY(0) rotate(0);          opacity: 1; }
  100% { transform: translateY(60vh) rotate(560deg);  opacity: 0; }
}


.welcome {
  position: absolute;
  left: 7%;
  top: 50%;
  z-index: 6;
  color: #3f6212;
  animation: welcomeIn .9s ease-out .25s both;
}
.welcome-hi {
  font-size: clamp(30px, 4.2vw, 54px);
  font-weight: 800;
  letter-spacing: 2px;
  line-height: 1.2;
}
.welcome-hi .wave {
  display: inline-block;
  color: #f59e0b;
  animation: sway 3.2s ease-in-out infinite;

}
.welcome-line {
  width: 56px; height: 4px; border-radius: 4px;
  background: #a3e635; margin: 18px 0 14px;
}
.welcome-sub {
  margin: 0;
  font-size: 15px; line-height: 1.9;
  color: #4d7c0f;
}
@keyframes welcomeIn {
  from { opacity: 0; transform: translateY(calc(-50% + 24px)); }
  to   { opacity: 1; transform: translateY(-50%); }
}

@media (max-width: 900px) {
  .welcome { left: 6%; top: 14%; transform: none; animation: none; }
  .welcome-hi { font-size: 26px; }
  .welcome-line { margin: 10px 0 8px; }
  .welcome-sub { font-size: 13px; }
}
@media (max-width: 600px) {
  .welcome { display: none; }
}

</style>
