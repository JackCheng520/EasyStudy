pipeline {
    agent any

    options {
        timestamps()
        disableConcurrentBuilds()
    }

    environment {
        ANDROID_HOME = 'D:\\Android\\Sdk'
        ANDROID_SDK_ROOT = 'D:\\Android\\Sdk'
        JAVA_HOME = 'C:\\Program Files\\Java\\jdk-17'
        GRADLE_USER_HOME = "${env.WORKSPACE}\\.gradle"
    }

    stages {
        stage('Prepare signing') {
            steps {
                script {
                    if (env.KEYSTORE_FILE && env.KEYSTORE_PASSWORD && env.KEY_ALIAS && env.KEY_PASSWORD) {
                        writeFile file: 'keystore.properties', text: """storeFile=${env.KEYSTORE_FILE}
storePassword=${env.KEYSTORE_PASSWORD}
keyAlias=${env.KEY_ALIAS}
keyPassword=${env.KEY_PASSWORD}
"""
                        echo 'Using provided release keystore credentials.'
                    } else {
                        echo 'No keystore credentials; release build will use debug signing fallback.'
                    }
                }
            }
        }

        stage('Assemble Release APK') {
            steps {
                script {
                    if (isUnix()) {
                        sh '''
                          set -e
                          chmod +x ./gradlew
                          ./gradlew clean assembleRelease --no-daemon --stacktrace
                        '''
                    } else {
                        bat 'gradlew.bat clean assembleRelease --no-daemon --stacktrace'
                    }
                }
            }
        }

        stage('Archive APK') {
            steps {
                archiveArtifacts artifacts: 'app/build/outputs/apk/release/*.apk', fingerprint: true
            }
        }
    }
}
