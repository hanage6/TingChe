<template>
  <div class="ai-chatbot" :class="{ open: isOpen }">
    <!-- 浮动按钮 -->
    <div class="chat-fab" @click="toggleChat" v-if="!isOpen">
      <div class="fab-pulse"></div>
      <el-icon :size="28"><ChatDotRound /></el-icon>
      <span class="fab-badge" v-if="unreadCount">{{ unreadCount }}</span>
    </div>

    <!-- 聊天窗口 -->
    <transition name="chat-slide">
      <div class="chat-window" v-if="isOpen">
        <div class="chat-header">
          <div class="header-left">
            <div class="ai-avatar">
              <el-icon :size="20"><MagicStick /></el-icon>
            </div>
            <div class="ai-info">
              <span class="ai-name">车辆智能助手</span>
              <span class="ai-status">在线</span>
            </div>
          </div>
          <div class="header-right">
            <el-button text class="header-btn" @click="clearChat" title="清空对话">
              <el-icon><Delete /></el-icon>
            </el-button>
            <el-button text class="header-btn" @click="toggleChat" title="关闭">
              <el-icon><Close /></el-icon>
            </el-button>
          </div>
        </div>

        <div class="chat-messages" ref="messagesRef">
          <!-- 欢迎消息 -->
          <div class="message-row ai" v-if="messages.length === 0">
            <div class="msg-avatar">
              <el-icon :size="18"><MagicStick /></el-icon>
            </div>
            <div class="msg-content">
              <div class="msg-bubble ai-bubble">
                <p class="msg-text">你好！我是车辆管理系统智能助手。</p>
                <p class="msg-text">你可以问我：</p>
                <div class="quick-questions">
                  <div class="quick-q" v-for="(q, i) in quickQuestions" :key="i" @click="sendQuick(q)">
                    {{ q }}
                  </div>
                </div>
              </div>
              <div class="msg-time">{{ formatNow }}</div>
            </div>
          </div>

          <!-- 消息列表 -->
          <div
            class="message-row"
            :class="msg.role"
            v-for="(msg, i) in messages"
            :key="i"
          >
            <div class="msg-avatar" v-if="msg.role === 'ai'">
              <el-icon :size="18"><MagicStick /></el-icon>
            </div>
            <div class="msg-content">
              <div class="msg-bubble" :class="msg.role === 'ai' ? 'ai-bubble' : 'user-bubble'">
                <p class="msg-text" v-html="formatMessage(msg.content)"></p>
              </div>
            </div>
            <div class="msg-avatar user-avatar-small" v-if="msg.role === 'user'">
              <span>{{ username?.charAt(0)?.toUpperCase() }}</span>
            </div>
          </div>

          <!-- 加载中 -->
          <div class="message-row ai" v-if="chatLoading">
            <div class="msg-avatar">
              <el-icon :size="18"><MagicStick /></el-icon>
            </div>
            <div class="msg-content">
              <div class="msg-bubble ai-bubble">
                <div class="typing-indicator">
                  <span></span><span></span><span></span>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div class="chat-input">
          <el-input
            v-model="inputMessage"
            placeholder="输入你的问题..."
            :rows="1"
            :autosize="{ minRows: 1, maxRows: 4 }"
            type="textarea"
            resize="none"
            @keydown.enter.exact.prevent="sendMessage"
            size="large"
            class="chat-textarea"
          />
          <el-button
            type="primary"
            circle
            size="large"
            @click="sendMessage"
            :loading="chatLoading"
            :disabled="!inputMessage.trim()"
            class="send-btn"
          >
            <el-icon><Promotion /></el-icon>
          </el-button>
        </div>
      </div>
    </transition>
  </div>
</template>

<script setup>
import { ref, computed, nextTick } from 'vue'
import { aiChat } from '@/api'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()
const isOpen = ref(false)
const messages = ref([])
const inputMessage = ref('')
const chatLoading = ref(false)
const messagesRef = ref(null)
const unreadCount = ref(0)

const username = computed(() => userStore.userInfo?.username || '用户')

const quickQuestions = [
  '本月车辆使用情况如何？',
  '哪些车辆需要保养？',
  '帮我查看最近的调度申请',
  '用车申请有哪些注意事项？'
]

const formatNow = computed(() => {
  const now = new Date()
  return `${now.getHours().toString().padStart(2, '0')}:${now.getMinutes().toString().padStart(2, '0')}`
})

const formatMessage = (text) => {
  if (!text) return ''
  // 先转义 HTML 特殊字符，防止 XSS
  const escaped = text
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;')
    .replace(/'/g, '&#x27;')
  // 再处理简单的 markdown 格式
  return escaped
    .replace(/&lt;br&gt;/g, '<br>')
    .replace(/\n/g, '<br>')
    .replace(/\*\*(.*?)\*\*/g, '<strong>$1</strong>')
    .replace(/`(.*?)`/g, '<code>$1</code>')
}
}

const toggleChat = () => {
  isOpen.value = !isOpen.value
  if (isOpen.value) {
    unreadCount.value = 0
    nextTick(scrollToBottom)
  }
}

const scrollToBottom = () => {
  if (messagesRef.value) {
    messagesRef.value.scrollTop = messagesRef.value.scrollHeight
  }
}

const clearChat = () => {
  messages.value = []
}

const sendMessage = async () => {
  const text = inputMessage.value.trim()
  if (!text || chatLoading.value) return

  messages.value.push({ role: 'user', content: text })
  inputMessage.value = ''
  chatLoading.value = true
  nextTick(scrollToBottom)

  try {
    const context = buildContext()
    const res = await aiChat(text, context)
    messages.value.push({
      role: 'ai',
      content: res.data?.response || '暂时无法回答，请稍后再试。'
    })
  } catch (error) {
    messages.value.push({
      role: 'ai',
      content: '抱歉，服务暂时不可用，请稍后再试。'
    })
  } finally {
    chatLoading.value = false
    nextTick(scrollToBottom)
    if (!isOpen.value) {
      unreadCount.value++
    }
  }
}

const sendQuick = (question) => {
  inputMessage.value = question
  sendMessage()
}

const buildContext = () => {
  return `当前用户: ${username.value}, 角色: ${userStore.userInfo?.roleName || '管理员'}`
}
</script>

<style scoped>
.ai-chatbot {
  position: fixed;
  bottom: 24px;
  right: 24px;
  z-index: 9999;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
}

/* 浮动按钮 */
.chat-fab {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  box-shadow: 0 6px 24px rgba(102, 126, 234, 0.5);
  transition: all 0.3s ease;
  position: relative;
}

.chat-fab:hover {
  transform: scale(1.1) translateY(-2px);
  box-shadow: 0 8px 30px rgba(102, 126, 234, 0.6);
}

.fab-pulse {
  position: absolute;
  inset: -4px;
  border-radius: 50%;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  opacity: 0.3;
  animation: pulse 2s ease-in-out infinite;
}

@keyframes pulse {
  0%, 100% { transform: scale(1); opacity: 0.3; }
  50% { transform: scale(1.2); opacity: 0.1; }
}

.fab-badge {
  position: absolute;
  top: -4px;
  right: -4px;
  width: 22px;
  height: 22px;
  border-radius: 50%;
  background: #ef4444;
  color: white;
  font-size: 11px;
  font-weight: 700;
  display: flex;
  align-items: center;
  justify-content: center;
  border: 2px solid white;
}

/* 聊天窗口 */
.chat-window {
  width: 400px;
  height: 560px;
  background: white;
  border-radius: 20px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.15);
  display: flex;
  flex-direction: column;
  overflow: hidden;
  border: 1px solid #e2e8f0;
}

.chat-slide-enter-active,
.chat-slide-leave-active {
  transition: all 0.3s ease;
}

.chat-slide-enter-from,
.chat-slide-leave-to {
  opacity: 0;
  transform: translateY(20px) scale(0.95);
}

/* 头部 */
.chat-header {
  padding: 16px 20px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.ai-avatar {
  width: 40px;
  height: 40px;
  border-radius: 12px;
  background: rgba(255, 255, 255, 0.2);
  display: flex;
  align-items: center;
  justify-content: center;
}

.ai-info {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.ai-name {
  font-size: 15px;
  font-weight: 600;
}

.ai-status {
  font-size: 11px;
  opacity: 0.8;
}

.header-right {
  display: flex;
  gap: 4px;
}

.header-btn {
  color: rgba(255, 255, 255, 0.8) !important;
  padding: 6px !important;
}

.header-btn:hover {
  color: white !important;
  background: rgba(255, 255, 255, 0.15) !important;
}

/* 消息区 */
.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 16px;
  display: flex;
  flex-direction: column;
  gap: 12px;
  background: #f8fafc;
}

.message-row {
  display: flex;
  gap: 8px;
  align-items: flex-end;
  max-width: 85%;
}

.message-row.ai {
  align-self: flex-start;
}

.message-row.user {
  align-self: flex-end;
  flex-direction: row-reverse;
}

.msg-avatar {
  width: 32px;
  height: 32px;
  border-radius: 10px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.user-avatar-small {
  background: linear-gradient(135deg, #10b981 0%, #059669 100%);
  font-size: 12px;
  font-weight: 700;
}

.msg-content {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.message-row.user .msg-content {
  align-items: flex-end;
}

.msg-bubble {
  padding: 10px 14px;
  border-radius: 14px;
  max-width: 100%;
  word-break: break-word;
}

.ai-bubble {
  background: white;
  color: #1e293b;
  border-bottom-left-radius: 4px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.06);
}

.user-bubble {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border-bottom-right-radius: 4px;
}

.msg-text {
  margin: 0;
  font-size: 13px;
  line-height: 1.6;
}

.msg-text :deep(code) {
  background: #f1f5f9;
  padding: 1px 4px;
  border-radius: 3px;
  font-size: 12px;
}

.msg-time {
  font-size: 10px;
  color: #94a3b8;
  padding: 0 4px;
}

/* 快捷问题 */
.quick-questions {
  display: flex;
  flex-direction: column;
  gap: 6px;
  margin-top: 8px;
}

.quick-q {
  font-size: 12px;
  padding: 6px 12px;
  background: linear-gradient(135deg, #f0f9ff 0%, #e0f2fe 100%);
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s;
  border: 1px solid #bae6fd;
  color: #1e40af;
}

.quick-q:hover {
  background: linear-gradient(135deg, #dbeafe 0%, #bfdbfe 100%);
  transform: translateX(4px);
}

/* 输入区 */
.chat-input {
  padding: 12px 16px;
  background: white;
  border-top: 1px solid #f1f5f9;
  display: flex;
  align-items: flex-end;
  gap: 8px;
}

.chat-textarea {
  flex: 1;
}

.chat-textarea :deep(.el-textarea__inner) {
  border-radius: 12px !important;
  padding: 10px 14px !important;
  border-color: #e2e8f0 !important;
  font-size: 13px;
}

.send-btn {
  flex-shrink: 0;
  width: 40px !important;
  height: 40px !important;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%) !important;
  border: none !important;
}

/* 打字指示器 */
.typing-indicator {
  display: flex;
  gap: 4px;
  padding: 4px 0;
}

.typing-indicator span {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: #94a3b8;
  animation: typing 1.4s ease-in-out infinite;
}

.typing-indicator span:nth-child(2) {
  animation-delay: 0.2s;
}

.typing-indicator span:nth-child(3) {
  animation-delay: 0.4s;
}

@keyframes typing {
  0%, 60%, 100% { transform: translateY(0); }
  30% { transform: translateY(-6px); }
}

/* 滚动条 */
.chat-messages::-webkit-scrollbar {
  width: 4px;
}

.chat-messages::-webkit-scrollbar-thumb {
  background: #cbd5e1;
  border-radius: 2px;
}

@media (max-width: 768px) {
  .chat-window {
    width: calc(100vw - 32px);
    height: 70vh;
    position: fixed;
    bottom: 16px;
    right: 16px;
  }
}
</style>
