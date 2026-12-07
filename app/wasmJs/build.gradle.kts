import top.yukonga.updater.buildlogic.ProjectConfig

plugins {
    id("updater.multiplatform")
    id("updater.compose")
}

kotlin {
    wasmJs {
        outputModuleName = ProjectConfig.APP_NAME
        browser {
            commonWebpackConfig {
                outputFileName = "${ProjectConfig.APP_NAME}.js"
            }
        }
        binaries.executable()
    }

    sourceSets {
        commonMain.dependencies {
            implementation(project(":shared"))
        }
        wasmJsMain.dependencies {
            npmDev("terser-webpack-plugin", libs.versions.terser.webpack.plugin)
        }
    }
}
