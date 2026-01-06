package com.simats.medpredict

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment

class YogaFragment : Fragment() {

    companion object {
        fun newInstance(items: List<String>): YogaFragment {
            val fragment = YogaFragment()
            val bundle = Bundle()
            bundle.putStringArrayList("items", ArrayList(items))
            fragment.arguments = bundle
            return fragment
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_yoga, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        val items = arguments?.getStringArrayList("items") ?: ArrayList<String>()
        val displayItems = if (items.isEmpty()) listOf("No specific yoga recommendations available.") else items

        val rv = view.findViewById<androidx.recyclerview.widget.RecyclerView>(R.id.rvYoga)
        if (rv != null) {
            rv.layoutManager = androidx.recyclerview.widget.LinearLayoutManager(context)
            rv.adapter = GuidanceDetailAdapter(displayItems)
        }
    }
}
