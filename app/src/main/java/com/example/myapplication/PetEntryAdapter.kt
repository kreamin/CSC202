import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.PetEntry
import com.example.myapplication.databinding.PetEntryItemBinding

class PetEntryAdapter(private val entries: List<PetEntry>) :
    RecyclerView.Adapter<PetEntryAdapter.PetEntryViewHolder>() {

    inner class PetEntryViewHolder(val binding: PetEntryItemBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PetEntryViewHolder {
        val binding =
            PetEntryItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return PetEntryViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PetEntryViewHolder, position: Int) {
        val entry = entries[position]
        holder.binding.titleText.text = entry.title
        holder.binding.dateText.text = entry.date
        holder.binding.addressText.text = entry.address
    }

    override fun getItemCount() = entries.size
}