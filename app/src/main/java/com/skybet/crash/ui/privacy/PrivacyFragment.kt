package com.skybet.crash.ui.privacy

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.skybet.crash.R
import com.skybet.crash.databinding.FragmentPrivacyBinding

class PrivacyFragment : Fragment(R.layout.fragment_privacy) {

    private lateinit var binding: FragmentPrivacyBinding

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding = FragmentPrivacyBinding.bind(view)
        binding.buttonBack.setOnClickListener {
            findNavController().navigateUp()
            it.setOnClickListener(null)
        }
    }
}