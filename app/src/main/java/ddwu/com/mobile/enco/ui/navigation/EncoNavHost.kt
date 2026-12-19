package ddwu.com.mobile.enco.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import ddwu.com.mobile.enco.data.datasource.MusicRemoteDataSource
import ddwu.com.mobile.enco.data.repository.MusicRepository
import ddwu.com.mobile.enco.data.repository.PlaceRepository
import ddwu.com.mobile.enco.data.repository.RecordPhotoRepository
import ddwu.com.mobile.enco.data.repository.RecordRepository
import ddwu.com.mobile.enco.ui.addrecord.ArtistSearchScreen
import ddwu.com.mobile.enco.ui.addrecord.TrackSearchScreen
import ddwu.com.mobile.enco.ui.addrecord.AddRecordScreen
import ddwu.com.mobile.enco.ui.addrecord.AddRecordViewModel
import ddwu.com.mobile.enco.ui.detail.RecordDetailScreen
import ddwu.com.mobile.enco.ui.detail.RecordDetailViewModel
import ddwu.com.mobile.enco.ui.main.MainScreen
import ddwu.com.mobile.enco.ui.main.RecordViewModel

private const val RECORD_LIST = "records"
private const val RECORD_DETAIL = "record-detail"
private const val RECORD_FORM = "record-form"
private const val RECORD_EDITOR = "record-editor"
private const val ARTIST_SEARCH = "artist-search"
private const val TRACK_SEARCH = "track-search"
private const val RECORD_ID = "recordId"

@Composable
internal fun EncoNavHost(
    recordRepository: RecordRepository,
    placeRepository: PlaceRepository,
    photoRepository: RecordPhotoRepository,
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()

    fun editorViewModelFactory(recordId: Int) = viewModelFactory {
        initializer {
            AddRecordViewModel(
                recordRepository,
                MusicRepository(MusicRemoteDataSource()),
                placeRepository,
                photoRepository,
                recordId.takeIf { it > 0 }
            )
        }
    }

    NavHost(navController, startDestination = RECORD_LIST, modifier = modifier) {
        composable(RECORD_LIST) { entry ->
            val factory = viewModelFactory {
                initializer { RecordViewModel(recordRepository) }
            }
            MainScreen(
                viewModel = viewModel(entry, factory = factory),
                getPlace = placeRepository::getPlace,
                onAddRecord = {
                    if (navController.currentBackStackEntry == entry) {
                        navController.navigate(RECORD_EDITOR)
                    }
                },
                onRecordClick = { id ->
                    if (navController.currentBackStackEntry == entry) {
                        navController.navigate("$RECORD_DETAIL/$id")
                    }
                }
            )
        }

        composable(
            route = "$RECORD_DETAIL/{$RECORD_ID}",
            arguments = listOf(navArgument(RECORD_ID) { type = NavType.IntType })
        ) { entry ->
            val recordId = requireNotNull(entry.arguments).getInt(RECORD_ID)
            val factory = viewModelFactory {
                initializer { RecordDetailViewModel(recordId, recordRepository) }
            }
            RecordDetailScreen(
                viewModel = viewModel(entry, factory = factory),
                getPlace = placeRepository::getPlace,
                onClose = {
                    navController.popBackStack("$RECORD_DETAIL/$recordId", inclusive = true)
                },
                onEdit = {
                    if (navController.currentBackStackEntry == entry) {
                        navController.navigate("$RECORD_EDITOR?$RECORD_ID=$recordId")
                    }
                }
            )
        }

        navigation(
            route = "$RECORD_EDITOR?$RECORD_ID={$RECORD_ID}",
            startDestination = RECORD_FORM,
            arguments = listOf(navArgument(RECORD_ID) {
                type = NavType.IntType
                defaultValue = 0
            })
        ) {
            composable(RECORD_FORM) { entry ->
                val parentEntry = remember(entry) {
                    navController.getBackStackEntry("$RECORD_EDITOR?$RECORD_ID={$RECORD_ID}")
                }
                val recordId = requireNotNull(parentEntry.arguments).getInt(RECORD_ID)
                val factory = editorViewModelFactory(recordId)
                AddRecordScreen(
                    viewModel = viewModel(parentEntry, factory = factory),
                    onClose = {
                        navController.popBackStack(
                            "$RECORD_EDITOR?$RECORD_ID={$RECORD_ID}", inclusive = true
                        )
                    },
                    onArtistSearch = {
                        if (navController.currentBackStackEntry == entry) {
                            navController.navigate(ARTIST_SEARCH)
                        }
                    },
                    onTrackSearch = {
                        if (navController.currentBackStackEntry == entry) {
                            navController.navigate(TRACK_SEARCH)
                        }
                    }
                )
            }
            composable(ARTIST_SEARCH) { entry ->
                val parentEntry = remember(entry) {
                    navController.getBackStackEntry("$RECORD_EDITOR?$RECORD_ID={$RECORD_ID}")
                }
                ArtistSearchScreen(
                    viewModel = viewModel<AddRecordViewModel>(
                        parentEntry,
                        factory = editorViewModelFactory(
                            requireNotNull(parentEntry.arguments).getInt(RECORD_ID)
                        )
                    ),
                    onBack = {
                        if (navController.currentBackStackEntry == entry) {
                            navController.popBackStack()
                        }
                    }
                )
            }
            composable(TRACK_SEARCH) { entry ->
                val parentEntry = remember(entry) {
                    navController.getBackStackEntry("$RECORD_EDITOR?$RECORD_ID={$RECORD_ID}")
                }
                TrackSearchScreen(
                    viewModel = viewModel<AddRecordViewModel>(
                        parentEntry,
                        factory = editorViewModelFactory(
                            requireNotNull(parentEntry.arguments).getInt(RECORD_ID)
                        )
                    ),
                    onBack = {
                        if (navController.currentBackStackEntry == entry) {
                            navController.popBackStack()
                        }
                    }
                )
            }
        }
    }
}
