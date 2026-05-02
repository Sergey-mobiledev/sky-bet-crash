package com.skybet.crash.ui.settings

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.skybet.crash.R
import com.skybet.crash.databinding.FragmentSettingsBinding
import org.koin.androidx.viewmodel.ext.android.viewModel

class SettingsFragment : Fragment(R.layout.fragment_settings), SettingsView {

    private lateinit var binding: FragmentSettingsBinding
    private val settingsFragmentViewModel by viewModel<SettingsFragmentViewModel>()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding = FragmentSettingsBinding.bind(view)
        settingsFragmentViewModel.attack(this)
        binding.apply {
//            showViewFromBottom(buttonBack)
//            showViewFromTop(settingsLayout)
            buttonBack.setOnClickListener {
                findNavController().popBackStack()
            }
            switchMusic.setSwitchTextAppearance(context, R.style.SwitchTextAppearance)
            switchMusic.setOnCheckedChangeListener { compoundButton, b ->
                if (compoundButton.isChecked) {
                    settingsFragmentViewModel.updateIsMusicOn(true)
                } else {
                    settingsFragmentViewModel.updateIsMusicOn(false)
                }
            }
            switchVolume.setSwitchTextAppearance(context, R.style.SwitchTextAppearance)
            switchVolume.setOnCheckedChangeListener { compoundButton, b ->
                if (compoundButton.isChecked) {
                    settingsFragmentViewModel.updateIsVolumeOn(true)
                } else {
                    settingsFragmentViewModel.updateIsVolumeOn(false)
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        settingsFragmentViewModel.detach()
    }

    override fun setMusic(isMusicOn: Boolean) {
        binding.apply {
            if (isMusicOn){
                settingsFragmentViewModel.playMusic(requireContext())
            } else {
                settingsFragmentViewModel.stopMusic()
            }
            if (switchMusic.isChecked != isMusicOn)
                switchMusic.isChecked = isMusicOn
        }
    }

    override fun setVolume(isVolumeOn: Boolean) {
        binding.apply {
            if (switchVolume.isChecked != isVolumeOn)
                switchVolume.isChecked = isVolumeOn
        }
    }
}