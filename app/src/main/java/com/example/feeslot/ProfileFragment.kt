package com.example.feeslot

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import com.example.feeslot.data.AppDb
import com.example.feeslot.databinding.FragmentProfileBinding

class ProfileFragment : Fragment() {
    private var _b: FragmentProfileBinding? = null
    private val b get() = _b!!

    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?): View {
        _b = FragmentProfileBinding.inflate(i, c, false)
        return b.root
    }

    override fun onViewCreated(v: View, s: Bundle?) {
        val ctx = requireContext()
        b.rowEdit.setOnClickListener { editName() }
        b.rowLang.setOnClickListener { Util.toggleLanguage(ctx) }
        b.rowPass.setOnClickListener { startActivity(Intent(ctx, ResetPasswordActivity::class.java)) }
        b.btnLogout.setOnClickListener {
            Session.clear(ctx)
            startActivity(Intent(ctx, LoginActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK))
        }
    }

    override fun onResume() { super.onResume(); load() }

    private fun load() {
        val u = Session.user(requireContext()) ?: return
        b.tvAvatar.text = u.fullName.split(" ").filter { it.isNotEmpty() }.take(2).joinToString("") { it.first().uppercase() }
        b.tvName.text = u.fullName
        b.tvUniId.text = u.universityId
        b.tvInfoName.text = u.fullName
        b.tvInfoId.text = u.universityId
        b.tvInfoEmail.text = u.email
    }

    private fun editName() {
        val ctx = requireContext()
        val u = Session.user(ctx) ?: return
        val pad = (24 * resources.displayMetrics.density).toInt()
        val et = EditText(ctx).apply { setText(u.fullName); setPadding(pad, pad / 2, pad, pad / 2) }
        AlertDialog.Builder(ctx)
            .setTitle(R.string.edit_name)
            .setView(et)
            .setPositiveButton(R.string.save) { _, _ ->
                val n = et.text.toString().trim()
                if (n.isNotEmpty()) { AppDb.get(ctx).users().updateName(u.id, n); load() }
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    override fun onDestroyView() { super.onDestroyView(); _b = null }
}
