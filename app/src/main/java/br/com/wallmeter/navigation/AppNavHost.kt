package br.com.wallmeter.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import br.com.wallmeter.EditorViewModel
import br.com.wallmeter.feature.manualmeasurement.MeasurementScreen
import br.com.wallmeter.feature.camerameasurement.CameraMeasurementScreen
import br.com.wallmeter.feature.materials.MaterialsScreen
import br.com.wallmeter.feature.openings.OpeningsScreen
import br.com.wallmeter.feature.projectform.ProjectFormScreen
import br.com.wallmeter.feature.projects.ProjectsScreen
import br.com.wallmeter.feature.results.ResultScreen

object Routes {
    const val PROJECTS = "projects"
    const val PROJECT_FORM = "project_form"
    const val MEASUREMENT = "measurement"
    const val CAMERA_MEASUREMENT = "camera_measurement"
    const val OPENINGS = "openings"
    const val MATERIALS = "materials"
    const val RESULT = "result"
}

@Composable
fun AppNavHost() {
    val navController = rememberNavController()
    val editorViewModel: EditorViewModel = viewModel(factory = EditorViewModel.Factory)

    NavHost(navController = navController, startDestination = Routes.PROJECTS) {
        composable(Routes.PROJECTS) {
            ProjectsScreen(
                onNewProject = {
                    editorViewModel.startNewProject()
                    navController.navigate(Routes.PROJECT_FORM)
                },
                onOpenProject = { projectId ->
                    editorViewModel.loadProject(projectId)
                    navController.navigate(Routes.RESULT)
                },
            )
        }
        composable(Routes.PROJECT_FORM) {
            ProjectFormScreen(
                viewModel = editorViewModel,
                onContinue = { navController.navigate(Routes.MEASUREMENT) },
                onBack = { navController.popBackStack() },
            )
        }
        composable(Routes.MEASUREMENT) {
            MeasurementScreen(
                viewModel = editorViewModel,
                onOpenCamera = { navController.navigate(Routes.CAMERA_MEASUREMENT) },
                onContinue = { navController.navigate(Routes.OPENINGS) },
                onBack = { navController.popBackStack() },
            )
        }
        composable(Routes.CAMERA_MEASUREMENT) {
            CameraMeasurementScreen(
                onApplyMeasurement = { width, height ->
                    editorViewModel.applyCameraMeasurement(width, height)
                    navController.popBackStack()
                },
                onBack = { navController.popBackStack() },
            )
        }
        composable(Routes.OPENINGS) {
            OpeningsScreen(
                viewModel = editorViewModel,
                onContinue = { navController.navigate(Routes.MATERIALS) },
                onBack = { navController.popBackStack() },
            )
        }
        composable(Routes.MATERIALS) {
            MaterialsScreen(
                viewModel = editorViewModel,
                onContinue = { navController.navigate(Routes.RESULT) },
                onBack = { navController.popBackStack() },
            )
        }
        composable(Routes.RESULT) {
            ResultScreen(
                viewModel = editorViewModel,
                onEditData = { navController.navigate(Routes.PROJECT_FORM) },
                onBackToHome = {
                    navController.popBackStack(Routes.PROJECTS, inclusive = false)
                },
            )
        }
    }
}
