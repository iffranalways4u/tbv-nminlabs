package com.tbv.totalrecovery.ui.fragment.eula

interface Eula {
    interface View {
        fun showEula(html: String)
        fun showEulaUrl(url: String)
        fun startLogin()
    }

    interface Presenter {
        fun init()
        fun onAgreeClicked()
    }
}
