<template>
  <image
    v-if="localSrc"
    :src="localSrc"
    :mode="mode"
    :style="customStyle"
    @error="onError"
  />
</template>

<script>
import { loadImage } from '@/utils/imageLoader.js'

export default {
  name: 'SmartImage',
  props: {
    src: { type: String, default: '' },
    mode: { type: String, default: 'aspectFit' },
    customStyle: { type: String, default: '' }
  },
  data() {
    return { localSrc: '' }
  },
  watch: {
    src: {
      immediate: true,
      async handler(val) {
        if (!val) {
          this.localSrc = ''
          this.$emit('error')
          return
        }
        const result = await loadImage(val)
        if (result) {
          this.localSrc = result
        } else {
          this.localSrc = ''
          this.$emit('error')
        }
      }
    }
  },
  methods: {
    onError() {
      this.localSrc = ''
      this.$emit('error')
    }
  }
}
</script>
