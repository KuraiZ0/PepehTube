import { build, Platform, Arch } from 'electron-builder'
import config from './ebuilder.config.mjs'
await build({ targets: Platform.LINUX.createTarget(['pacman'], Arch.x64), config, publish: 'never' })
