<template>
  <!-- Rangée de profils : un clic change le flux affiché -->
  <div class="chips">
    <button
      v-for="profile in profiles"
      :key="profile._id"
      class="chip"
      :class="{ active: profile._id === activeId }"
      :aria-pressed="profile._id === activeId"
      dir="auto"
      @click="selectProfile(profile._id)"
    >
      {{ profile._id === MAIN_PROFILE_ID ? t('Profile.All Channels') : profile.name }}
    </button>
    <RouterLink
      class="chip"
      to="/settings/profile"
      :title="t('Profile.Go To Profile Manager')"
      :aria-label="t('Profile.Go To Profile Manager')"
    >
      <FontAwesomeIcon :icon="['fas', 'plus']" />
    </RouterLink>
  </div>
</template>

<script setup>
import { FontAwesomeIcon } from '@fortawesome/vue-fontawesome'
import { computed } from 'vue'
import { useI18n } from 'vue-i18n'

import store from '../../store/index'
import { MAIN_PROFILE_ID } from '../../../constants'

const { t } = useI18n()

const profiles = computed(() => store.getters.getProfileList)
const activeId = computed(() => store.getters.getActiveProfile._id)

/**
 * @param {string} id
 */
function selectProfile(id) {
  store.commit('setActiveProfile', id)
}
</script>

<style scoped src="./ProfileChips.css" />
