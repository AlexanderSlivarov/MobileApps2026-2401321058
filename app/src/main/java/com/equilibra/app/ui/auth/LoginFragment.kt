package com.equilibra.app.ui.auth

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.equilibra.app.R
import com.equilibra.app.databinding.FragmentLoginBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

/** The first screen when nobody is signed in: email, password, "Sign in" or "Create account". */
@AndroidEntryPoint
class LoginFragment : Fragment() {
    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!

    private val viewModel: LoginViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?,
    ) {
        super.onViewCreated(view, savedInstanceState)
        binding.buttonSignIn.setOnClickListener { viewModel.signIn(email(), password()) }
        binding.buttonRegister.setOnClickListener { viewModel.register(email(), password()) }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    binding.progress.isVisible = state.loading
                    binding.buttonSignIn.isEnabled = !state.loading
                    binding.buttonRegister.isEnabled = !state.loading
                    binding.textError.isVisible = state.error != null
                    state.error?.let { binding.textError.setText(it) }
                    if (state.signedIn) openApp()
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun email() = binding.editEmail.text.toString()

    private fun password() = binding.editPassword.text.toString()

    /** Goes to Me and removes this screen, so Back does not return to the sign-in form. */
    private fun openApp() {
        findNavController().navigate(R.id.action_login_to_selfAssessment)
    }
}
