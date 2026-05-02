package com.skybet.crash.ui.profile

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.DefaultItemAnimator
import androidx.recyclerview.widget.GridLayoutManager
import com.skybet.crash.R
import com.skybet.crash.data.model.ItemAvatar
import com.skybet.crash.databinding.FragmentProfileBinding
import org.koin.androidx.viewmodel.ext.android.viewModel

class ProfileFragment : Fragment(R.layout.fragment_profile), ProfileView {

    private lateinit var binding: FragmentProfileBinding
    private val profileFragmentViewModel by viewModel<ProfileFragmentViewModel>()
    private val itemAvatarAdapter = ItemAvatarAdapter(selectAvatar = {
        profileFragmentViewModel.selectAvatar(it)
    })

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding = FragmentProfileBinding.bind(view)
        profileFragmentViewModel.attack(this)
        binding.apply {
            avatarsList.apply {
                layoutManager = GridLayoutManager(context, 2)
                adapter = itemAvatarAdapter
                isMotionEventSplittingEnabled = false
                val itemAnimator = this.itemAnimator
                if (itemAnimator is DefaultItemAnimator) {
                    itemAnimator.supportsChangeAnimations = false
                }
            }
            buttonBack.setOnClickListener {
                findNavController().navigateUp()
                it.setOnClickListener(null)
            }
            buttonSave.setOnClickListener {
                profileFragmentViewModel.saveUser(usernameEditText.editableText.toString())
                it.setOnClickListener(null)
            }
            usernameEditText.setOnFocusChangeListener { _, hasFocus ->
                if (hasFocus) {
                    usernameEditTextLayout.hint = getString(R.string.write_your_name)
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        profileFragmentViewModel.detach()
    }

    override fun setAvatars(avatars: List<ItemAvatar>) {
        itemAvatarAdapter.submitList(avatars)
    }

    override fun setUsername(username: String) {
        if (username != "")
            binding.usernameEditTextLayout.hint = username
    }

    override fun navigateUp() {
        findNavController().navigateUp()
    }
}