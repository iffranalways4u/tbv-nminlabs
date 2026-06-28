# TBVme
[![Build Status](https://app.bitrise.io/app/364d1b0f37a9b0a7/status.svg?token=O5XrsGF64nN2qrMbaYtAhw&branch=master)](https://app.bitrise.io/app/364d1b0f37a9b0a7)

This is the TBVme Android app project.  
The app is already published in [Play Store](https://play.google.com/store/apps/details?id=com.tbv.totalrecovery).

## Accounts 

- [Firebase Prod](https://console.firebase.google.com/project/tbv-prod/overview)
- [Firebase Staging](https://console.firebase.google.com/project/tbv-staging/overview)
- [Bitrise](https://app.bitrise.io/app/364d1b0f37a9b0a7#/builds)
- [Zeplin](https://app.zeplin.io/project/5b4f54c5832d6e437c647e38/dashboard)
- [Google Play Store](https://play.google.com/apps/publish/?account=7115275131579383471#AppListPlace) Sign in with TBVMECO@gmail.com account

## Architecture (MVP)

- Do not add bussiness rules in the `View`. It should only call the Android API to perform UI actions.
- Do not save state in the `View`.
- Every click/tab/animation listener should call the `Presenter` to decide the next action.
- Write unit tests for the `Presenter` using `Mockito` and `Roboletric`. We are not writing unit tests for the `View`.
- Use `RxJava` for asynchronous calls.
- Use `Dagger` for dependency injection.
- Try to use `ConstraintLayout` as your root view.
- Use `ThreeThen` API to handle dates.

## Flavors:

- **Dev:** Does not send crashes or logs to `Firebase`. 
- **Staging:** Does send crashes and logs to `Firebase staging`.
- **Prod:** Does send crashes and logs to `Firebase prod`.  Does not allow you to use mock locations. 

Notes:
- Configuration paramaters for each build variant are defined in `build.gradle` file.
- `Dev` and `Staging` share the same `google_maps_api.xml` and `google-services.json` files.
- `Staging` and `Prod` allow you to send logs to `Firebase Crashlytics` when using `Timber.e(e: Exception)`.

## Lint

We are using [ktlint](https://github.com/shyiko/ktlint) as our lint tool. 

- It runs before each build (local builds included).
- If it fails, reports are stored in `app/build/ktlint.xml`. You can fix the errors manually or by running `./gradlew ktlintFormat`.

## Deployment

We are using [Bitrise](https://app.bitrise.io/app/364d1b0f37a9b0a7#/builds) as our Continuos Integration tool.  
Signing credentials to upload the app to the Play Store are stored [there](https://app.bitrise.io/app/364d1b0f37a9b0a7#/workflow) (Worflows / Code Signing)

Workflows:
- **Primary:** It runs for each push and ensures that ktlint `./gradlew testDevDebugUnitTest` does not fail.
- **Deploy:** It runs for each merge to master and updates version code, version name and outputs a release APK file. To download the signed APK and mappings file tap on the corresponding build and go to `Apps & Artifacts`.

**TODO:** We could automatically upload the APK to Play Store (currently we are doing it manually).

## Networking

We are using the Apollo framework to access the GraphQL API.  
To update the local copy of the schema (required when changes are made to the API), run `downloadApolloSchema` and `generateApolloSources` tasks.
