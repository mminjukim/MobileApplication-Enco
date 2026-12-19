package ddwu.com.mobile.enco.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import ddwu.com.mobile.enco.data.repository.MusicRepository
import ddwu.com.mobile.enco.data.repository.PlaceRepository
import ddwu.com.mobile.enco.data.repository.RecordPhotoRepository
import ddwu.com.mobile.enco.data.repository.RecordRepository
import ddwu.com.mobile.enco.ui.addrecord.AddRecordScreen
import ddwu.com.mobile.enco.ui.addrecord.AddRecordViewModel
import ddwu.com.mobile.enco.ui.detail.RecordDetailScreen
import ddwu.com.mobile.enco.ui.detail.RecordDetailViewModel
import ddwu.com.mobile.enco.ui.main.MainScreen
import ddwu.com.mobile.enco.ui.main.RecordViewModel

private const val RECORD_LIST = "records"
private const val RECORD_DETAIL = "record-detail"
private const val RECORD_FORM = "record-form"
private const val RECORD_ID = "recordId"

@Composable
internal fun EncoNavHost(
    recordRepository: RecordRepository,
    placeRepository: PlaceRepository,
    photoRepository: RecordPhotoRepository,
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()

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
                        navController.navigate(RECORD_FORM)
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
                        navController.navigate("$RECORD_FORM?$RECORD_ID=$recordId")
                    }
                }
            )
        }

        composable(
            route = "$RECORD_FORM?$RECORD_ID={$RECORD_ID}",
            arguments = listOf(navArgument(RECORD_ID) {
                type = NavType.IntType
                defaultValue = 0
            })
        ) { entry ->
            val recordIdArg = requireNotNull(entry.arguments).getInt(RECORD_ID)
            val editRecordId = if (recordIdArg > 0) recordIdArg else null
            val factory = viewModelFactory {
                initializer {
                    AddRecordViewModel(
                        recordRepository,
                        MusicRepository(),
                        placeRepository,
                        photoRepository,
                        editRecordId
                    )
                }
            }
            AddRecordScreen(
                viewModel = viewModel(entry, factory = factory),
                onClose = {
                    navController.popBackStack("$RECORD_FORM?$RECORD_ID=$recordIdArg", inclusive = true)
                }
            )
        }
    }
}
