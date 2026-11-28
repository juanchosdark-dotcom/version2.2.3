package com.example.ui.editor

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AddToPhotos
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.FileCopy
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material.icons.filled.Subtitles
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AssistChip
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.core.ergonomics.InputDeviceMode
import com.example.core.media.model.PreviewQualityProfile
import com.example.core.media.model.RenderSettings
import com.example.core.media.playback.PreviewPlayerState
import com.example.core.model.BuiltInLutPresets
import com.example.core.model.ClipKind
import com.example.core.model.RippleScope
import com.example.core.storage.TempCacheStorageManager
import com.example.ui.theme.LocalTrackColors
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
internal fun StudioHeaderBar(
  projectName: String,
  playheadMs: Long,
  totalDurationMs: Long,
  inputMode: InputDeviceMode,
  renderSettings: RenderSettings,
  canUndo: Boolean,
  canRedo: Boolean,
  onUndo: () -> Unit,
  onRedo: () -> Unit,
  onSetPreviewQuality: (PreviewQualityProfile) -> Unit,
  onToggleProxies: () -> Unit,
  onOpenShortcuts: () -> Unit,
  compactSingleRow: Boolean = false,
  onNavigateBack: (() -> Unit)? = null,
) {
  var showPlaybackSettings by remember { mutableStateOf(false) }

  Surface(
    color = MaterialTheme.colorScheme.surface,
    tonalElevation = 1.dp,
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      Row(
        modifier =
          Modifier
            .fillMaxWidth()
            .padding(
              horizontal = if (compactSingleRow) 10.dp else 12.dp,
              vertical = if (compactSingleRow) 2.dp else 4.dp,
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        if (onNavigateBack != null) {
          IconButton(
            onClick = onNavigateBack,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("editor_back_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = stringResource(R.string.cd_navigate_back),
              tint = MaterialTheme.colorScheme.onSurface,
            )
          }
        }
        if (compactSingleRow) {
          Row(
            modifier = Modifier.weight(1f).padding(end = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text(
              text = projectName,
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.SemiBold,
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(1f, fill = false),
            )
            Surface(
              color = MaterialTheme.colorScheme.surfaceVariant,
              shape = RoundedCornerShape(4.dp),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
              modifier = Modifier.testTag("input_mode_badge"),
            ) {
              Text(
                text = inputMode.label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
              )
            }
            Surface(
              color = MaterialTheme.colorScheme.surfaceContainerLowest,
              shape = RoundedCornerShape(6.dp),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.40f)),
              modifier = Modifier.testTag("header_timecode_readout"),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = formatTimecode(playheadMs),
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.primary,
                )
                Text(
                  text = " / ${formatTimecode(totalDurationMs)}",
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
            Text(
              text = "${renderSettings.previewQuality.targetHeight}p",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
            )
          }
        } else {
          Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Text(
                text = projectName,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false),
              )
              Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(4.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.testTag("input_mode_badge"),
              ) {
                Text(
                  text = inputMode.label,
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.secondary,
                  modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                )
              }
            }

            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                shape = RoundedCornerShape(6.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.40f)),
                modifier = Modifier.testTag("header_timecode_readout"),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text(
                    text = formatTimecode(playheadMs),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                  )
                  Text(
                    text = " / ${formatTimecode(totalDurationMs)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }

              Text(
                text = "${renderSettings.previewQuality.targetHeight}p",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
          IconButton(
            onClick = onUndo,
            enabled = canUndo,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("undo_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.Undo,
              contentDescription = stringResource(R.string.cd_undo),
            )
          }
          IconButton(
            onClick = onRedo,
            enabled = canRedo,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("redo_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.Redo,
              contentDescription = stringResource(R.string.cd_redo),
            )
          }
          Box {
            IconButton(
              onClick = { showPlaybackSettings = true },
              modifier =
                Modifier
                  .minimumInteractiveComponentSize()
                  .testTag("quick_playback_settings_button"),
            ) {
              Icon(
                imageVector = Icons.Default.Settings,
                contentDescription = stringResource(R.string.cd_quick_playback_settings),
                tint =
                  if (showPlaybackSettings) {
                    MaterialTheme.colorScheme.secondary
                  } else {
                    MaterialTheme.colorScheme.onSurface
                  },
              )
            }

            DropdownMenu(
              expanded = showPlaybackSettings,
              onDismissRequest = { showPlaybackSettings = false },
            ) {
              Text(
                text = stringResource(R.string.menu_preview_resolution),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
              )
              PreviewQualityProfile.entries.forEach { profile ->
                val isSelected = renderSettings.previewQuality == profile
                DropdownMenuItem(
                  text = { Text(profile.label) },
                  leadingIcon = {
                    if (isSelected) {
                      Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                      )
                    } else {
                      Spacer(modifier = Modifier.size(20.dp))
                    }
                  },
                  onClick = {
                    onSetPreviewQuality(profile)
                    showPlaybackSettings = false
                  },
                  modifier = Modifier.testTag("menu_quality_${profile.name}"),
                )
              }
              HorizontalDivider()
              DropdownMenuItem(
                text = { Text(stringResource(R.string.menu_use_proxies)) },
                trailingIcon = {
                  Text(
                    text = if (renderSettings.useProxiesForPreview) "ON" else "OFF",
                    style = MaterialTheme.typography.labelSmall,
                    color =
                      if (renderSettings.useProxiesForPreview) {
                        MaterialTheme.colorScheme.secondary
                      } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                      },
                  )
                },
                onClick = {
                  onToggleProxies()
                  showPlaybackSettings = false
                },
                modifier = Modifier.testTag("menu_toggle_proxies"),
              )
              HorizontalDivider()
              DropdownMenuItem(
                text = { Text(stringResource(R.string.title_keyboard_shortcuts)) },
                leadingIcon = {
                  Icon(imageVector = Icons.Default.Keyboard, contentDescription = null)
                },
                onClick = {
                  showPlaybackSettings = false
                  onOpenShortcuts()
                },
                modifier = Modifier.testTag("menu_open_shortcuts"),
              )
            }
          }
        }
      }
      HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ActivePreviewSummaryCard(
  uiState: TimelineSkeletonUiState,
  previewState: PreviewPlayerState,
  onBeginScrub: () -> Unit,
  onPlayheadScrub: (Long) -> Unit,
  onEndScrub: () -> Unit,
  onSeekToStart: () -> Unit,
  onStepBackFrame: () -> Unit,
  onTogglePlayPause: () -> Unit,
  onStepForwardFrame: () -> Unit,
  onToggleLoop: () -> Unit,
  onToggleSnap: () -> Unit,
  onOpenCacheProxyTools: () -> Unit = {},
  modifier: Modifier = Modifier,
  compact: Boolean = false,
  fillAvailableHeight: Boolean = false,
  outerHorizontalPadding: Dp = 12.dp,
  outerVerticalPadding: Dp = 2.dp,
) {
  val totalMs = uiState.timeline.totalDurationMs.coerceAtLeast(1_000L)
  val selectedClip = uiState.selectedClip
  val isLoopEnabled = uiState.isPreviewLoopEnabled || previewState.isLoopEnabled
  val trackColors = LocalTrackColors.current

  val videoCfg = selectedClip?.takeIf { it.kind == ClipKind.VIDEO }?.videoConfig
  val adjCfg = selectedClip?.takeIf { it.kind == ClipKind.ADJUSTMENT }?.adjustmentConfig
  val resolvedColor =
    when {
      videoCfg != null -> BuiltInLutPresets.resolveEffectiveColor(videoCfg, uiState.savedLutPresets)
      adjCfg != null -> BuiltInLutPresets.resolveEffectiveColor(adjCfg, uiState.savedLutPresets)
      else -> null
    }
  val hasFx =
    (resolvedColor?.hasColorModifications == true) ||
      (videoCfg != null && (abs(videoCfg.rotationDegrees) > 0.5f || abs(videoCfg.scale - 1f) > 0.01f))
  val videoTelemetry =
    buildString {
      if (previewState.videoWidth > 0 && previewState.videoHeight > 0) {
        append(" · ${previewState.videoWidth}x${previewState.videoHeight}")
      }
      if (previewState.videoRotationDegrees != 0) {
        append(" · ${previewState.videoRotationDegrees}°")
      }
      val activeLut = resolvedColor?.activeLut
      if (activeLut != null) {
        append(" · ${activeLut.shortCode}")
      } else if (hasFx) {
        append(" · FX")
      }
      if (previewState.isScrubbing) append(" · SYNC")
    }

  val cacheLedColor =
    when {
      previewState.activeProxyCount > 0 ||
        (uiState.renderSettings.useProxiesForPreview && uiState.cacheStorageStats.proxiesBytes > 0L) ->
        trackColors.audioTrack
      previewState.diagnosticNotice != null ||
        uiState.cacheStorageStats.totalCacheBytes > 150L * 1024L * 1024L ->
        trackColors.markerAmber
      else -> MaterialTheme.colorScheme.secondary
    }
  val cacheStatusLabel =
    if (uiState.cacheStorageStats.totalCacheBytes > 0L) {
      stringResource(
        R.string.label_cache_status,
        TempCacheStorageManager.formatBytes(uiState.cacheStorageStats.totalCacheBytes),
      )
    } else {
      stringResource(R.string.label_cache_clean)
    }

  Surface(
    color = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(12.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier =
      modifier
        .fillMaxWidth()
        .let { if (fillAvailableHeight) it.fillMaxHeight() else it }
        .padding(horizontal = outerHorizontalPadding, vertical = outerVerticalPadding),
  ) {
    if (!fillAvailableHeight) {
      Column(
        modifier =
          Modifier
            .fillMaxWidth()
            .padding(
              horizontal = if (compact) 8.dp else 10.dp,
              vertical = if (compact) 3.dp else 4.dp,
            ),
        verticalArrangement = Arrangement.spacedBy(2.dp),
      ) {
        Slider(
          value = uiState.timeline.playheadMs.toFloat().coerceIn(0f, totalMs.toFloat()),
          onValueChange = {
            onBeginScrub()
            onPlayheadScrub(it.toLong())
          },
          onValueChangeFinished = onEndScrub,
          valueRange = 0f..totalMs.toFloat(),
          colors =
            SliderDefaults.colors(
              thumbColor = MaterialTheme.colorScheme.primary,
              activeTrackColor = MaterialTheme.colorScheme.primary,
              inactiveTrackColor = MaterialTheme.colorScheme.outlineVariant,
            ),
          modifier = Modifier.fillMaxWidth().height(20.dp).testTag("playhead_slider"),
        )

        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          TransportControlsTray(
            hasPlayableMedia = previewState.hasPlayableMedia,
            isPlaying = previewState.isPlaying,
            isLoopEnabled = isLoopEnabled,
            onSeekToStart = onSeekToStart,
            onStepBackFrame = onStepBackFrame,
            onTogglePlayPause = onTogglePlayPause,
            onStepForwardFrame = onStepForwardFrame,
            onToggleLoop = onToggleLoop,
          )

          Row(
            modifier =
              Modifier
                .weight(1f)
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.End),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            FilterChip(
              selected = uiState.ergonomics.snapEnabled,
              onClick = onToggleSnap,
              leadingIcon = {
                Icon(
                  imageVector = Icons.Default.GridOn,
                  contentDescription = null,
                  modifier = Modifier.size(14.dp),
                )
              },
              label = { Text(stringResource(R.string.label_snap_short)) },
              modifier = Modifier.testTag("snap_toggle_chip"),
            )
          }
        }

        Box(
          modifier = Modifier.fillMaxWidth().height(16.dp),
          contentAlignment = Alignment.CenterStart,
        ) {
          if (uiState.lastStatusMessage != null) {
            Text(
              text = uiState.lastStatusMessage,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.tertiary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.testTag("status_feedback_text"),
            )
          }
        }
      }
    } else {
      Column(
        modifier =
          Modifier
            .fillMaxWidth()
            .fillMaxHeight()
            .verticalScroll(rememberScrollState())
            .padding(
              horizontal = if (compact) 8.dp else 10.dp,
              vertical = if (compact) 4.dp else 6.dp,
            ),
        verticalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 6.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text =
              selectedClip?.let {
                "${it.label} (${formatTimecode(it.durationMs)})$videoTelemetry"
              } ?: "${stringResource(R.string.label_no_clip_selected)}$videoTelemetry",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
          )

          val openCacheProxyCd = stringResource(R.string.cd_open_cache_proxy_tools)
          Surface(
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            shape = RoundedCornerShape(8.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier =
              Modifier
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(8.dp))
                .semantics { contentDescription = openCacheProxyCd }
                .clickable(onClick = onOpenCacheProxyTools)
                .testTag("cache_proxy_status_indicator"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
              Box(
                modifier =
                  Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(cacheLedColor),
              )
              Text(
                text =
                  if (previewState.activeProxyCount > 0) {
                    "$cacheStatusLabel · ${previewState.activeProxyCount}p"
                  } else {
                    cacheStatusLabel
                  },
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
              )
            }
          }
        }

        val controlsContent: @Composable () -> Unit = {
          FilterChip(
            selected = uiState.ergonomics.snapEnabled,
            onClick = onToggleSnap,
            leadingIcon = {
              Icon(
                imageVector = Icons.Default.GridOn,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
              )
            },
            label = {
              Text(
                if (uiState.ergonomics.snapEnabled) {
                  stringResource(R.string.label_snap_on)
                } else {
                  stringResource(R.string.label_snap_off)
                },
              )
            },
            modifier = Modifier.testTag("snap_toggle_chip"),
          )
        }

        if (compact) {
          FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
          ) {
            controlsContent()
          }
        } else {
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            controlsContent()
          }
        }

        if (uiState.lastStatusMessage != null) {
          Text(
            text = uiState.lastStatusMessage,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.tertiary,
            modifier = Modifier.testTag("status_feedback_text"),
          )
        }

        Slider(
          value = uiState.timeline.playheadMs.toFloat().coerceIn(0f, totalMs.toFloat()),
          onValueChange = {
            onBeginScrub()
            onPlayheadScrub(it.toLong())
          },
          onValueChangeFinished = onEndScrub,
          valueRange = 0f..totalMs.toFloat(),
          colors =
            SliderDefaults.colors(
              thumbColor = MaterialTheme.colorScheme.primary,
              activeTrackColor = MaterialTheme.colorScheme.primary,
              inactiveTrackColor = MaterialTheme.colorScheme.outlineVariant,
            ),
          modifier = Modifier.fillMaxWidth().height(24.dp).testTag("playhead_slider"),
        )

        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.Center,
        ) {
          TransportControlsTray(
            hasPlayableMedia = previewState.hasPlayableMedia,
            isPlaying = previewState.isPlaying,
            isLoopEnabled = isLoopEnabled,
            onSeekToStart = onSeekToStart,
            onStepBackFrame = onStepBackFrame,
            onTogglePlayPause = onTogglePlayPause,
            onStepForwardFrame = onStepForwardFrame,
            onToggleLoop = onToggleLoop,
          )
        }
      }
    }
  }
}

@Composable
internal fun CompactLandscapeTransportStrip(
  uiState: TimelineSkeletonUiState,
  previewState: PreviewPlayerState,
  onBeginScrub: () -> Unit,
  onPlayheadScrub: (Long) -> Unit,
  onEndScrub: () -> Unit,
  onSeekToStart: () -> Unit,
  onStepBackFrame: () -> Unit,
  onTogglePlayPause: () -> Unit,
  onStepForwardFrame: () -> Unit,
  onToggleLoop: () -> Unit,
  onToggleSnap: () -> Unit,
  modifier: Modifier = Modifier,
  outerHorizontalPadding: Dp = 8.dp,
) {
  val totalMs = uiState.timeline.totalDurationMs.coerceAtLeast(1_000L)
  val isLoopEnabled = uiState.isPreviewLoopEnabled || previewState.isLoopEnabled

  Surface(
    color = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(12.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier =
      modifier
        .fillMaxWidth()
        .padding(horizontal = outerHorizontalPadding, vertical = 2.dp)
        .testTag("compact_landscape_transport_strip"),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
      verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
      Slider(
        value = uiState.timeline.playheadMs.toFloat().coerceIn(0f, totalMs.toFloat()),
        onValueChange = {
          onBeginScrub()
          onPlayheadScrub(it.toLong())
        },
        onValueChangeFinished = onEndScrub,
        valueRange = 0f..totalMs.toFloat(),
        colors =
          SliderDefaults.colors(
            thumbColor = MaterialTheme.colorScheme.primary,
            activeTrackColor = MaterialTheme.colorScheme.primary,
            inactiveTrackColor = MaterialTheme.colorScheme.outlineVariant,
          ),
        modifier = Modifier.fillMaxWidth().height(20.dp).testTag("playhead_slider"),
      )

      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        FilledIconButton(
          onClick = onTogglePlayPause,
          enabled = previewState.hasPlayableMedia,
          colors =
            IconButtonDefaults.filledIconButtonColors(
              containerColor = MaterialTheme.colorScheme.primary,
              contentColor = MaterialTheme.colorScheme.onPrimary,
              disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
              disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            ),
          modifier = Modifier.minimumInteractiveComponentSize().testTag("preview_play_pause_button"),
        ) {
          Icon(
            imageVector = if (previewState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
            contentDescription = stringResource(R.string.action_play_pause_preview),
          )
        }

        FilterChip(
          selected = uiState.ergonomics.snapEnabled,
          onClick = onToggleSnap,
          leadingIcon = {
            Icon(
              imageVector = Icons.Default.GridOn,
              contentDescription = null,
              modifier = Modifier.size(14.dp),
            )
          },
          label = {
            Text(
              if (uiState.ergonomics.snapEnabled) {
                stringResource(R.string.label_snap_on)
              } else {
                stringResource(R.string.label_snap_off)
              },
            )
          },
          modifier = Modifier.testTag("snap_toggle_chip"),
        )

        IconButton(
          onClick = onStepBackFrame,
          modifier = Modifier.minimumInteractiveComponentSize().testTag("transport_step_back_button"),
        ) {
          Icon(
            imageVector = Icons.Default.ChevronLeft,
            contentDescription = stringResource(R.string.cd_transport_step_back),
            tint = MaterialTheme.colorScheme.onSurface,
          )
        }

        IconButton(
          onClick = onStepForwardFrame,
          modifier = Modifier.minimumInteractiveComponentSize().testTag("transport_step_forward_button"),
        ) {
          Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = stringResource(R.string.cd_transport_step_forward),
            tint = MaterialTheme.colorScheme.onSurface,
          )
        }

        IconButton(
          onClick = onSeekToStart,
          modifier = Modifier.minimumInteractiveComponentSize().testTag("transport_start_button"),
        ) {
          Icon(
            imageVector = Icons.Default.SkipPrevious,
            contentDescription = stringResource(R.string.cd_transport_start),
            tint = MaterialTheme.colorScheme.onSurface,
          )
        }

        IconButton(
          onClick = onToggleLoop,
          modifier = Modifier.minimumInteractiveComponentSize().testTag("transport_loop_button"),
        ) {
          Icon(
            imageVector = Icons.Default.Repeat,
            contentDescription = stringResource(R.string.cd_transport_loop),
            tint =
              if (isLoopEnabled) {
                MaterialTheme.colorScheme.secondary
              } else {
                MaterialTheme.colorScheme.onSurfaceVariant
              },
          )
        }
      }
    }
  }
}

@Composable
private fun TransportControlsTray(
  hasPlayableMedia: Boolean,
  isPlaying: Boolean,
  isLoopEnabled: Boolean,
  onSeekToStart: () -> Unit,
  onStepBackFrame: () -> Unit,
  onTogglePlayPause: () -> Unit,
  onStepForwardFrame: () -> Unit,
  onToggleLoop: () -> Unit,
) {
  Surface(
    color = MaterialTheme.colorScheme.surfaceContainerHigh,
    shape = RoundedCornerShape(12.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = Modifier.testTag("transport_controls_tray"),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
      IconButton(
        onClick = onSeekToStart,
        modifier = Modifier.minimumInteractiveComponentSize().testTag("transport_start_button"),
      ) {
        Icon(
          imageVector = Icons.Default.SkipPrevious,
          contentDescription = stringResource(R.string.cd_transport_start),
          tint = MaterialTheme.colorScheme.onSurface,
        )
      }

      IconButton(
        onClick = onStepBackFrame,
        modifier = Modifier.minimumInteractiveComponentSize().testTag("transport_step_back_button"),
      ) {
        Icon(
          imageVector = Icons.Default.ChevronLeft,
          contentDescription = stringResource(R.string.cd_transport_step_back),
          tint = MaterialTheme.colorScheme.onSurface,
        )
      }

      FilledIconButton(
        onClick = onTogglePlayPause,
        enabled = hasPlayableMedia,
        colors =
          IconButtonDefaults.filledIconButtonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
          ),
        modifier = Modifier.minimumInteractiveComponentSize().testTag("preview_play_pause_button"),
      ) {
        Icon(
          imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
          contentDescription = stringResource(R.string.action_play_pause_preview),
        )
      }

      IconButton(
        onClick = onStepForwardFrame,
        modifier =
          Modifier
            .minimumInteractiveComponentSize()
            .testTag("transport_step_forward_button"),
      ) {
        Icon(
          imageVector = Icons.Default.ChevronRight,
          contentDescription = stringResource(R.string.cd_transport_step_forward),
          tint = MaterialTheme.colorScheme.onSurface,
        )
      }

      IconButton(
        onClick = onToggleLoop,
        modifier = Modifier.minimumInteractiveComponentSize().testTag("transport_loop_button"),
      ) {
        Icon(
          imageVector = Icons.Default.Repeat,
          contentDescription = stringResource(R.string.cd_transport_loop),
          tint =
            if (isLoopEnabled) {
              MaterialTheme.colorScheme.secondary
            } else {
              MaterialTheme.colorScheme.onSurfaceVariant
            },
        )
      }
    }
  }
}

private data class RailActionSpec(
  val icon: ImageVector,
  val label: String,
  val contentDescription: String,
  val isSelected: Boolean = false,
  val enabled: Boolean = true,
  val isCutOrTrim: Boolean = false,
  val isDanger: Boolean = false,
  val onClick: () -> Unit,
  val tag: String,
)

@Composable
internal fun RightEditActionRail(
  uiState: TimelineSkeletonUiState,
  onSplitAtPlayhead: () -> Unit,
  onToggleTrimPanel: () -> Unit,
  onToggleAdjustmentsPanel: () -> Unit,
  onQuickColorLut: () -> Unit,
  onToggleKeyframesPanel: () -> Unit,
  onDuplicateClip: () -> Unit,
  onToggleRipple: () -> Unit,
  onCycleRippleScope: () -> Unit,
  onToggleClipEnabled: () -> Unit,
  onToggleClipMuted: () -> Unit = {},
  onUpdateSelectedClipVolume: (Float, Boolean) -> Unit = { _, _ -> },
  onBeginClipAudioEdit: () -> Unit = {},
  onEndClipAudioEdit: () -> Unit = {},
  onDeleteClip: () -> Unit,
  onAddMarker: () -> Unit,
  onOpenAudioTools: () -> Unit,
  onOpenSubtitlesBatch: () -> Unit,
  onOpenAttributesSnapshots: () -> Unit,
  onClearSelection: () -> Unit = {},
  onQuickAddAudio: () -> Unit = {},
  onQuickAddOverlay: () -> Unit = {},
  onQuickAddEffects: () -> Unit = {},
  onQuickAddText: () -> Unit = {},
  railWidth: Dp = 116.dp,
  compact: Boolean = false,
  modifier: Modifier = Modifier,
) {
  val selectedClip = uiState.selectedClip
  val selectedTrack = selectedClip?.let { clip -> uiState.timeline.tracks.find { it.trackId == clip.trackId } }
  val isSelectedLocked = selectedClip?.isLocked == true || selectedTrack?.isLocked == true
  val rippleEnabled = uiState.timeline.editOptions.rippleEnabled
  val rippleScope = uiState.timeline.editOptions.rippleScope
  val trackColors = LocalTrackColors.current

  val isOverlayVideo =
    selectedClip?.kind == ClipKind.VIDEO &&
      (selectedTrack?.isOverlay == true || selectedClip.videoConfig?.isOverlayContent == true)
  val isVideo = selectedClip?.kind == ClipKind.VIDEO
  val isAudio = selectedClip?.kind == ClipKind.AUDIO
  val isSubtitle = selectedClip?.kind == ClipKind.SUBTITLE
  val isAdjustment = selectedClip?.kind == ClipKind.ADJUSTMENT
  val hasClipAudio = isVideo || isAudio
  val clipAudioVolume =
    when (selectedClip?.kind) {
      ClipKind.VIDEO -> selectedClip.videoConfig?.volume ?: 1f
      ClipKind.AUDIO -> selectedClip.audioConfig?.volume ?: 1f
      else -> 1f
    }
  val isClipMuted = hasClipAudio && clipAudioVolume <= 0.001f
  val canColorLutSelected = isVideo || isAdjustment
  val canKeyframeSelected = isVideo || isAudio
  var showQuickVolumeMenu by remember { mutableStateOf(false) }

  val contextLabel =
    when {
      isOverlayVideo -> stringResource(R.string.context_mode_overlay)
      isVideo -> stringResource(R.string.context_mode_video)
      isAudio -> stringResource(R.string.context_mode_audio)
      isSubtitle -> stringResource(R.string.context_mode_subtitle)
      isAdjustment -> stringResource(R.string.context_mode_adjustment)
      else -> stringResource(R.string.context_mode_timeline)
    }
  val contextAccent =
    when {
      isOverlayVideo -> MaterialTheme.colorScheme.primary
      isVideo -> trackColors.videoTrack
      isAudio -> trackColors.audioTrack
      isSubtitle -> trackColors.subtitleTrack
      isAdjustment -> trackColors.adjustmentTrack
      else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

  val actions = mutableListOf<RailActionSpec>()
  if (selectedClip != null) {
    actions +=
      RailActionSpec(
        icon = Icons.Default.ContentCut,
        label = stringResource(R.string.action_split_playhead),
        contentDescription = stringResource(R.string.cd_split_clip),
        isCutOrTrim = true,
        onClick = onSplitAtPlayhead,
        tag = "split_button",
      )
    actions +=
      RailActionSpec(
        icon = Icons.Default.Straighten,
        label = stringResource(R.string.action_trim_range),
        contentDescription = stringResource(R.string.title_trim_panel),
        isSelected = uiState.activeSubPanel == EditorToolSubPanel.TRIM,
        isCutOrTrim = true,
        enabled = !isSelectedLocked,
        onClick = onToggleTrimPanel,
        tag = "open_trim_panel_button",
      )
    actions +=
      RailActionSpec(
        icon = Icons.Default.Tune,
        label = stringResource(R.string.title_inspector_console),
        contentDescription = stringResource(R.string.title_adjustments_panel),
        isSelected = uiState.activeSubPanel == EditorToolSubPanel.ADJUSTMENTS,
        onClick = onToggleAdjustmentsPanel,
        tag = "open_adjustments_panel_button",
      )
    actions +=
      RailActionSpec(
        icon = Icons.Default.FileCopy,
        label = stringResource(R.string.action_duplicate_clip),
        contentDescription = stringResource(R.string.cd_duplicate_clip),
        enabled = selectedTrack?.isLocked != true,
        onClick = onDuplicateClip,
        tag = "duplicate_clip_button",
      )
    actions +=
      RailActionSpec(
        icon = Icons.Default.DeleteOutline,
        label = stringResource(R.string.dock_label_delete),
        contentDescription = stringResource(R.string.cd_delete_clip),
        isDanger = true,
        enabled = !isSelectedLocked,
        onClick = onDeleteClip,
        tag = "delete_clip_button",
      )
    if (hasClipAudio) {
      actions +=
        RailActionSpec(
          icon =
            if (isClipMuted) {
              Icons.AutoMirrored.Filled.VolumeUp
            } else {
              Icons.AutoMirrored.Filled.VolumeOff
            },
          label =
            if (isClipMuted) {
              stringResource(R.string.dock_label_unmute)
            } else {
              stringResource(R.string.action_mute_clip)
            },
          contentDescription = stringResource(R.string.cd_mute_selected_clip),
          isSelected = isClipMuted,
          isCutOrTrim = isClipMuted,
          enabled = !isSelectedLocked,
          onClick = onToggleClipMuted,
          tag = "toggle_mute_selected_clip_button",
        )
    }
    if (canColorLutSelected) {
      actions +=
        RailActionSpec(
          icon = Icons.Default.Palette,
          label = stringResource(R.string.action_quick_lut),
          contentDescription = stringResource(R.string.cd_quick_inspector_lut),
          isSelected =
            uiState.activeSubPanel == EditorToolSubPanel.ADJUSTMENTS &&
              uiState.activeInspectorTab == InspectorTab.COLOR_LUT,
          onClick = onQuickColorLut,
          tag = "open_lut_quick_button",
        )
    }
    if (canKeyframeSelected) {
      actions +=
        RailActionSpec(
          icon = Icons.Default.Diamond,
          label = stringResource(R.string.action_keyframes),
          contentDescription = stringResource(R.string.editor_keyframes_title),
          isSelected = uiState.activeSubPanel == EditorToolSubPanel.KEYFRAMES,
          onClick = onToggleKeyframesPanel,
          tag = "open_keyframes_panel_button",
        )
    }
    if (hasClipAudio) {
      actions +=
        RailActionSpec(
          icon = Icons.Default.GraphicEq,
          label = stringResource(R.string.action_audio_tools),
          contentDescription = stringResource(R.string.action_audio_tools),
          isSelected = uiState.activeSheet == EditorToolSheet.AUDIO,
          onClick = onOpenAudioTools,
          tag = "open_audio_tools_chip",
        )
    }
    if (isSubtitle) {
      actions +=
        RailActionSpec(
          icon = Icons.Default.Subtitles,
          label = stringResource(R.string.action_subtitles_batch),
          contentDescription = stringResource(R.string.action_subtitles_batch),
          isSelected = uiState.activeSheet == EditorToolSheet.SUBTITLES,
          onClick = onOpenSubtitlesBatch,
          tag = "open_subtitles_chip",
        )
    }
    val isClipEnabled = selectedClip.isEnabled
    actions +=
      RailActionSpec(
        icon = if (isClipEnabled) Icons.Default.VisibilityOff else Icons.Default.Visibility,
        label =
          if (isClipEnabled) {
            stringResource(R.string.dock_label_disable)
          } else {
            stringResource(R.string.dock_label_enable)
          },
        contentDescription = stringResource(R.string.cd_toggle_clip_enabled),
        isSelected = !isClipEnabled,
        isCutOrTrim = !isClipEnabled,
        enabled = selectedTrack?.isLocked != true,
        onClick = onToggleClipEnabled,
        tag = "toggle_enable_button",
      )
    actions +=
      RailActionSpec(
        icon = Icons.Default.LibraryMusic,
        label = stringResource(R.string.quick_dock_add_audio),
        contentDescription = stringResource(R.string.cd_quick_dock_add_audio),
        isSelected = uiState.activeInsertRequest?.kind == TimelineInsertKind.AUDIO,
        onClick = onQuickAddAudio,
        tag = "quick_add_audio_button",
      )
    actions +=
      RailActionSpec(
        icon = Icons.Default.AddToPhotos,
        label = stringResource(R.string.quick_dock_add_overlay),
        contentDescription = stringResource(R.string.cd_quick_dock_add_overlay),
        isSelected = uiState.activeInsertRequest?.kind == TimelineInsertKind.OVERLAY,
        onClick = onQuickAddOverlay,
        tag = "quick_add_overlay_button",
      )
    actions +=
      RailActionSpec(
        icon = Icons.Default.AutoFixHigh,
        label = stringResource(R.string.quick_dock_add_effects),
        contentDescription = stringResource(R.string.cd_quick_dock_add_effects),
        isSelected = uiState.activeInsertRequest?.kind == TimelineInsertKind.EFFECTS,
        isCutOrTrim = true,
        onClick = onQuickAddEffects,
        tag = "quick_add_effects_button",
      )
    actions +=
      RailActionSpec(
        icon = Icons.Default.TextFields,
        label = stringResource(R.string.quick_dock_add_text),
        contentDescription = stringResource(R.string.cd_quick_dock_add_text),
        isSelected = uiState.activeInsertRequest?.kind == TimelineInsertKind.TEXT,
        onClick = onQuickAddText,
        tag = "quick_add_text_button",
      )
  } else {
    actions +=
      RailActionSpec(
        icon = Icons.Default.LibraryMusic,
        label = stringResource(R.string.quick_dock_add_audio),
        contentDescription = stringResource(R.string.cd_quick_dock_add_audio),
        isSelected = uiState.activeInsertRequest?.kind == TimelineInsertKind.AUDIO,
        onClick = onQuickAddAudio,
        tag = "quick_add_audio_button",
      )
    actions +=
      RailActionSpec(
        icon = Icons.Default.AddToPhotos,
        label = stringResource(R.string.quick_dock_add_overlay),
        contentDescription = stringResource(R.string.cd_quick_dock_add_overlay),
        isSelected = uiState.activeInsertRequest?.kind == TimelineInsertKind.OVERLAY,
        onClick = onQuickAddOverlay,
        tag = "quick_add_overlay_button",
      )
    actions +=
      RailActionSpec(
        icon = Icons.Default.AutoFixHigh,
        label = stringResource(R.string.quick_dock_add_effects),
        contentDescription = stringResource(R.string.cd_quick_dock_add_effects),
        isSelected = uiState.activeInsertRequest?.kind == TimelineInsertKind.EFFECTS,
        isCutOrTrim = true,
        onClick = onQuickAddEffects,
        tag = "quick_add_effects_button",
      )
    if (uiState.timeline.clips.isNotEmpty()) {
      actions +=
        RailActionSpec(
          icon = Icons.Default.ContentCut,
          label = stringResource(R.string.action_split_playhead),
          contentDescription = stringResource(R.string.cd_split_clip),
          isCutOrTrim = true,
          onClick = onSplitAtPlayhead,
          tag = "split_button",
        )
    }
    actions +=
      RailActionSpec(
        icon = Icons.Default.TextFields,
        label = stringResource(R.string.quick_dock_add_text),
        contentDescription = stringResource(R.string.cd_quick_dock_add_text),
        isSelected = uiState.activeInsertRequest?.kind == TimelineInsertKind.TEXT,
        onClick = onQuickAddText,
        tag = "quick_add_text_button",
      )
    actions +=
      RailActionSpec(
        icon = Icons.Default.GraphicEq,
        label = stringResource(R.string.action_audio_tools),
        contentDescription = stringResource(R.string.action_audio_tools),
        isSelected = uiState.activeSheet == EditorToolSheet.AUDIO,
        onClick = onOpenAudioTools,
        tag = "open_audio_tools_chip",
      )
    actions +=
      RailActionSpec(
        icon = Icons.Default.Subtitles,
        label = stringResource(R.string.action_subtitles_batch),
        contentDescription = stringResource(R.string.action_subtitles_batch),
        isSelected = uiState.activeSheet == EditorToolSheet.SUBTITLES,
        onClick = onOpenSubtitlesBatch,
        tag = "open_subtitles_chip",
      )
  }
  actions +=
    RailActionSpec(
      icon = Icons.Default.BookmarkAdd,
      label = stringResource(R.string.action_add_marker),
      contentDescription = stringResource(R.string.cd_add_marker),
      onClick = onAddMarker,
      tag = "add_marker_button",
    )
  actions +=
    RailActionSpec(
      icon = Icons.Default.Layers,
      label = if (rippleEnabled) stringResource(R.string.action_ripple_on) else stringResource(R.string.action_ripple_off),
      contentDescription = stringResource(R.string.cd_toggle_ripple),
      isSelected = rippleEnabled,
      onClick = onToggleRipple,
      tag = "ripple_toggle_button",
    )
  if (rippleEnabled) {
    actions +=
      RailActionSpec(
        icon = Icons.Default.Speed,
        label =
          when (rippleScope) {
            RippleScope.SAME_TRACK -> stringResource(R.string.dock_label_ripple_track)
            RippleScope.ALL_TRACKS -> stringResource(R.string.dock_label_ripple_all)
          },
        contentDescription = stringResource(R.string.action_ripple_scope_all),
        isSelected = rippleScope == RippleScope.ALL_TRACKS,
        onClick = onCycleRippleScope,
        tag = "ripple_scope_chip",
      )
  }
  actions +=
    RailActionSpec(
      icon = Icons.Default.ContentCopy,
      label = stringResource(R.string.dock_label_attributes),
      contentDescription = stringResource(R.string.action_attributes_snapshots),
      isSelected = uiState.activeSheet == EditorToolSheet.ATTRIBUTES_SNAPSHOTS,
      onClick = onOpenAttributesSnapshots,
      tag = "open_attrs_snapshots_chip",
    )

  Box(
    modifier =
      modifier
        .width(railWidth)
        .fillMaxHeight()
        .padding(top = 4.dp, bottom = 4.dp, end = 6.dp, start = 2.dp)
        .testTag("right_edit_action_rail"),
  ) {
    Surface(
      color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.96f),
      shape = RoundedCornerShape(14.dp),
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
      shadowElevation = 6.dp,
      modifier = Modifier.fillMaxWidth().fillMaxHeight().testTag("floating_contextual_dock"),
    ) {
      Column(modifier = Modifier.fillMaxWidth().fillMaxHeight().animateContentSize()) {
        Column(
          modifier =
            Modifier
              .fillMaxWidth()
              .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.55f))
              .padding(horizontal = 6.dp, vertical = 4.dp),
          verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
              modifier = Modifier.weight(1f),
            ) {
              Box(
                modifier =
                  Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(contextAccent),
              )
              Text(
                text = contextLabel,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, lineHeight = 11.sp),
                fontWeight = FontWeight.Bold,
                color = contextAccent,
                maxLines = 2,
                softWrap = true,
                modifier = Modifier.testTag("contextual_dock_mode_label"),
              )
            }
            if (selectedClip != null) {
              Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.85f),
                shape = RoundedCornerShape(999.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier =
                  Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .clickable(onClick = onClearSelection)
                    .testTag("clear_clip_selection_button"),
              ) {
                Box(modifier = Modifier.padding(4.dp), contentAlignment = Alignment.Center) {
                  Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = stringResource(R.string.cd_clear_selection),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(11.dp),
                  )
                }
              }
            }
          }

          if (selectedClip != null && hasClipAudio) {
            Box {
              val volPct = (clipAudioVolume * 100f).roundToInt()
              val quickVolCd = stringResource(R.string.cd_quick_volume_clip)
              Surface(
                color =
                  if (isClipMuted) {
                    MaterialTheme.colorScheme.error.copy(alpha = 0.16f)
                  } else {
                    MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.85f)
                  },
                shape = RoundedCornerShape(999.dp),
                border =
                  BorderStroke(
                    1.dp,
                    if (isClipMuted) {
                      MaterialTheme.colorScheme.error.copy(alpha = 0.65f)
                    } else {
                      MaterialTheme.colorScheme.outlineVariant
                    },
                  ),
                modifier =
                  Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(999.dp))
                    .semantics { contentDescription = quickVolCd }
                    .clickable(enabled = !isSelectedLocked) {
                      showQuickVolumeMenu = true
                    }
                    .testTag("selected_clip_volume_pill"),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterHorizontally),
                ) {
                  Icon(
                    imageVector =
                      if (isClipMuted) {
                        Icons.AutoMirrored.Filled.VolumeOff
                      } else {
                        Icons.AutoMirrored.Filled.VolumeUp
                      },
                    contentDescription = null,
                    tint =
                      if (isClipMuted) {
                        MaterialTheme.colorScheme.error
                      } else {
                        MaterialTheme.colorScheme.primary
                      },
                    modifier = Modifier.size(11.dp),
                  )
                  Text(
                    text =
                      if (isClipMuted) {
                        stringResource(R.string.label_clip_muted_short)
                      } else {
                        stringResource(R.string.label_clip_volume_short, volPct)
                      },
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, fontFeatureSettings = "tnum"),
                    fontWeight = FontWeight.SemiBold,
                    color =
                      if (isClipMuted) {
                        MaterialTheme.colorScheme.error
                      } else {
                        MaterialTheme.colorScheme.onSurface
                      },
                    maxLines = 1,
                  )
                }
              }

              DropdownMenu(
                expanded = showQuickVolumeMenu,
                onDismissRequest = { showQuickVolumeMenu = false },
                modifier = Modifier.testTag("quick_volume_popover"),
              ) {
                Column(
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                  verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Text(
                    text =
                      if (isClipMuted) {
                        stringResource(R.string.label_clip_muted_short)
                      } else {
                        stringResource(R.string.label_volume_pct, volPct)
                      },
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                  )
                  Slider(
                    value = clipAudioVolume.coerceIn(0f, 2f),
                    onValueChange = { nextVol ->
                      onBeginClipAudioEdit()
                      onUpdateSelectedClipVolume(nextVol, true)
                    },
                    onValueChangeFinished = {
                      onEndClipAudioEdit()
                    },
                    valueRange = 0f..2f,
                    modifier = Modifier.defaultMinSize(minWidth = 180.dp).testTag("quick_volume_slider"),
                  )
                  Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    listOf(0f to "0%", 0.5f to "50%", 1f to "100%", 1.5f to "150%").forEach { (presetVol, presetLabel) ->
                      FilterChip(
                        selected = abs(clipAudioVolume - presetVol) < 0.03f,
                        onClick = {
                          onUpdateSelectedClipVolume(presetVol, false)
                          showQuickVolumeMenu = false
                        },
                        label = { Text(presetLabel, style = MaterialTheme.typography.labelSmall) },
                        modifier = Modifier.testTag("quick_volume_preset_${(presetVol * 100f).roundToInt()}"),
                      )
                    }
                  }
                }
              }
            }
          }
        }

        HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)

        val columns = if (railWidth < 110.dp) 1 else 2
        Column(
          modifier =
            Modifier
              .weight(1f)
              .fillMaxWidth()
              .verticalScroll(rememberScrollState())
              .padding(horizontal = 4.dp, vertical = 4.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          actions.chunked(columns).forEach { rowItems ->
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              rowItems.forEach { spec ->
                StudioDockActionButton(
                  icon = spec.icon,
                  label = spec.label,
                  contentDescription = spec.contentDescription,
                  isSelected = spec.isSelected,
                  onClick = spec.onClick,
                  tag = spec.tag,
                  enabled = spec.enabled,
                  isCutOrTrim = spec.isCutOrTrim,
                  isDanger = spec.isDanger,
                  compact = compact,
                  modifier = Modifier.weight(1f),
                )
              }
              if (columns == 2 && rowItems.size == 1) {
                Spacer(modifier = Modifier.weight(1f))
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun StudioDockActionButton(
  icon: ImageVector,
  label: String,
  contentDescription: String,
  isSelected: Boolean,
  onClick: () -> Unit,
  tag: String,
  enabled: Boolean = true,
  isCutOrTrim: Boolean = false,
  isDanger: Boolean = false,
  compact: Boolean = false,
  modifier: Modifier = Modifier,
) {
  val haptic = LocalHapticFeedback.current
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()

  val pressScale by animateFloatAsState(
    targetValue = if (isPressed && enabled) 0.92f else 1f,
    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessHigh),
    label = "dock_press_scale",
  )

  val accentColor =
    when {
      isDanger -> MaterialTheme.colorScheme.error
      isCutOrTrim -> MaterialTheme.colorScheme.tertiary
      else -> MaterialTheme.colorScheme.primary
    }

  val targetContainer =
    when {
      isPressed && enabled -> accentColor.copy(alpha = 0.24f)
      isSelected -> accentColor.copy(alpha = 0.18f)
      isCutOrTrim && !isSelected -> MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f)
      else -> MaterialTheme.colorScheme.surface.copy(alpha = 0.72f)
    }

  val targetContent =
    when {
      isDanger -> MaterialTheme.colorScheme.error
      isSelected -> accentColor
      isCutOrTrim -> MaterialTheme.colorScheme.tertiary
      isPressed && enabled -> accentColor
      else -> MaterialTheme.colorScheme.onSurface
    }

  val targetBorder =
    when {
      isPressed && enabled -> accentColor.copy(alpha = 0.9f)
      isSelected -> accentColor.copy(alpha = 0.85f)
      isCutOrTrim -> MaterialTheme.colorScheme.tertiary.copy(alpha = 0.45f)
      else -> MaterialTheme.colorScheme.outlineVariant
    }

  val containerColor by animateColorAsState(targetValue = targetContainer, label = "dock_bg")
  val contentColor by animateColorAsState(targetValue = targetContent, label = "dock_fg")
  val borderColor by animateColorAsState(targetValue = targetBorder, label = "dock_border")

  Surface(
    color = containerColor,
    shape = RoundedCornerShape(10.dp),
    border = BorderStroke(1.dp, borderColor),
    modifier =
      modifier
        .graphicsLayer {
          scaleX = pressScale
          scaleY = pressScale
        }
        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
        .minimumInteractiveComponentSize()
        .clip(RoundedCornerShape(10.dp))
        .alpha(if (enabled) 1f else 0.36f)
        .clickable(
          enabled = enabled,
          interactionSource = interactionSource,
          indication = ripple(bounded = true, color = accentColor),
          onClick = {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onClick()
          },
        )
        .testTag(tag),
  ) {
    Column(
      modifier =
        Modifier
          .fillMaxWidth()
          .padding(
            horizontal = if (compact) 3.dp else 4.dp,
            vertical = if (compact) 5.dp else 6.dp,
          ),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = contentDescription,
        tint = contentColor,
        modifier = Modifier.size(if (compact) 16.dp else 18.dp),
      )
      Spacer(modifier = Modifier.height(2.dp))
      Text(
        text = label,
        style =
          MaterialTheme.typography.labelSmall.copy(
            fontSize = if (compact) 8.5.sp else 9.sp,
            lineHeight = 10.5.sp,
          ),
        fontWeight = if (isSelected || isCutOrTrim) FontWeight.SemiBold else FontWeight.Medium,
        color = contentColor,
        textAlign = TextAlign.Center,
        maxLines = 2,
        softWrap = true,
        modifier = Modifier.fillMaxWidth(),
      )
    }
  }
}

internal fun formatTimecode(ms: Long): String {
  val totalSeconds = (ms / 1000L).coerceAtLeast(0L)
  val minutes = totalSeconds / 60L
  val seconds = totalSeconds % 60L
  val tenths = (ms % 1000L) / 100L
  return String.format(Locale.US, "%02d:%02d.%d", minutes, seconds, tenths)
}
