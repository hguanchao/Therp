import type { Directive } from 'vue'
import { useAuthStore } from '@/stores/auth'

export const permission: Directive<HTMLElement, string> = {
  mounted(element, binding) {
    const auth = useAuthStore()
    if (binding.value && !auth.can(binding.value)) {
      element.remove()
    }
  },
}
