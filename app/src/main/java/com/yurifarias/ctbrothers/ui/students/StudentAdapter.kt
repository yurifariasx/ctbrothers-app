package com.yurifarias.ctbrothers.ui.students

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.color.MaterialColors
import com.yurifarias.ctbrothers.R
import com.yurifarias.ctbrothers.databinding.ItemStudentBinding
import com.yurifarias.ctbrothers.domain.model.Student
import com.yurifarias.ctbrothers.domain.model.StudentStatus
import androidx.appcompat.R as AppCompatR
import com.google.android.material.R as MaterialR

/**
 * Desenha a lista de alunos. O ListAdapter só atualiza os itens que mudaram.
 * [onStudentClick] é chamado quando o usuário toca em um aluno.
 */
class StudentAdapter(
    private val onStudentClick: (Student) -> Unit,
) : ListAdapter<Student, StudentAdapter.StudentViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): StudentViewHolder {
        val binding = ItemStudentBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return StudentViewHolder(binding, onStudentClick)
    }

    override fun onBindViewHolder(holder: StudentViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class StudentViewHolder(
        private val binding: ItemStudentBinding,
        private val onStudentClick: (Student) -> Unit,
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(student: Student) {
            val context = binding.root.context

            binding.nameText.text = student.fullName
            binding.detailsText.text =
                context.getString(R.string.student_details, student.ageOn(), student.phone)
            binding.statusText.setText(student.status.labelRes())
            binding.root.setOnClickListener { onStudentClick(student) }

            // Ativo em verde (cor da marca); os demais em cinza discreto.
            // colorPrimary vem do AppCompat; colorOnSurfaceVariant vem do Material.
            val colorAttr = if (student.status == StudentStatus.ACTIVE) {
                AppCompatR.attr.colorPrimary
            } else {
                MaterialR.attr.colorOnSurfaceVariant
            }
            binding.statusText.setTextColor(MaterialColors.getColor(binding.statusText, colorAttr))
        }
    }

    private object DiffCallback : DiffUtil.ItemCallback<Student>() {
        // Mesmo aluno = mesmo id.
        override fun areItemsTheSame(oldItem: Student, newItem: Student) = oldItem.id == newItem.id

        // Conteúdo igual = todos os campos iguais (data class).
        override fun areContentsTheSame(oldItem: Student, newItem: Student) = oldItem == newItem
    }
}