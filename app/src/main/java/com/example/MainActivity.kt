@@ -284,6 +284,9 @@ fun ElaraApp(
                                 onNextPhrase = viewModel::selectNextPhrase,
                                 onPrevPhrase = viewModel::selectPreviousPhrase,
                                 onLaunchAdaptiveDrill = viewModel::launchAdaptiveDrill,
+                                onDemonstrateCorrection = viewModel::demonstrateCorrection,
+                                onStartRetry = viewModel::startRetry,
+                                onDismissCorrection = viewModel::dismissCorrection,
                                 onSelectAppLanguage = viewModel::setAppLanguage
                             )
                         } else {
