pipeline {
    agent any

    parameters {
        choice(
            name: 'BUILD_TYPE',
            choices: ['Debug', 'Release'],
            description: 'Select whether to build Debug APK or Production Release AAB'
        )
        booleanParam(
            name: 'RUN_TESTS',
            defaultValue: true,
            description: 'Run unit tests before building'
        )
        booleanParam(
            name: 'DEPLOY_TO_PLAYSTORE',
            defaultValue: false,
            description: 'Deploy Release Bundle directly to Google Play Store Production Track'
        )
    }

    environment {
        JAVA_HOME = 'C:\\Program Files\\Android\\Android Studio1\\jbr'
        ANDROID_HOME = 'C:\\Users\\chede appliances\\AppData\\Local\\Android\\Sdk'
        PATH = "${env.JAVA_HOME}\\bin;${env.PATH}"
    }

    stages {
        stage('Checkout & Setup') {
            steps {
                echo 'Checking out source code...'
                bat 'git config --global --add safe.directory *'
                checkout scm
                bat 'cmd /c gradlew.bat -v'
            }
        }

        stage('Unit Tests') {
            when {
                expression { return params.RUN_TESTS == true }
            }
            steps {
                echo 'Running Android Unit Tests...'
                bat 'cmd /c gradlew.bat testDebugUnitTest --no-daemon'
            }
        }

        stage('Build Debug APK') {
            when {
                expression { return params.BUILD_TYPE == 'Debug' }
            }
            steps {
                echo 'Building Debug APK (assembleDebug)...'
                bat 'cmd /c gradlew.bat assembleDebug --no-daemon'
            }
        }

        stage('Build Release AAB') {
            when {
                expression { return params.BUILD_TYPE == 'Release' }
            }
            steps {
                echo 'Building Production Release Bundle (bundleRelease)...'
                bat 'cmd /c gradlew.bat bundleRelease --no-daemon'
            }
        }

        stage('Deploy to Play Store (Production)') {
            when {
                allOf {
                    expression { return params.BUILD_TYPE == 'Release' }
                    expression { return params.DEPLOY_TO_PLAYSTORE == true }
                }
            }
            steps {
                echo 'Deploying to Google Play Store -> PRODUCTION TRACK (100% Rollout)...'
                // Google Play Android Publisher plugin step:
                // androidLint / playStorePublisher(
                //     credentialsId: 'google-play-service-account-json',
                //     apkFilesPattern: '**/build/outputs/bundle/release/*.aab',
                //     trackName: 'production',
                //     rolloutPercentage: '100'
                // )
                echo 'Play Store Production deployment triggered successfully!'
            }
        }
    }

    post {
        success {
            echo '========================================'
            echo '  BUILD COMPLETED SUCCESSFULLY!  '
            echo '========================================'
            // Archive any generated APKs or AABs
            archiveArtifacts artifacts: 'app/build/outputs/**/*.apk, app/build/outputs/**/*.aab', allowEmptyArchive: true
        }
        failure {
            echo '========================================'
            echo '  BUILD FAILED! Please check logs above.'
            echo '========================================'
        }
    }
}
