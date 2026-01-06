package com.simats.medpredict

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment

class FoodPlanFragment : Fragment() {

    companion object {
        fun newInstance(items: List<String>): FoodPlanFragment {
            val fragment = FoodPlanFragment()
            val bundle = Bundle()
            // Ensure we pass an ArrayList<String>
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
        return inflater.inflate(R.layout.fragment_food_plan, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        // Default to a friendly message if null/empty, though API should provide data
        val items = arguments?.getStringArrayList("items") ?: ArrayList<String>()
        val displayItems = if (items.isEmpty()) listOf("No specific food recommendations available.") else items

        val rv = view.findViewById<androidx.recyclerview.widget.RecyclerView>(R.id.rvFoodPlan)
        if (rv != null) {
            rv.layoutManager = androidx.recyclerview.widget.LinearLayoutManager(context)
            rv.adapter = GuidanceDetailAdapter(displayItems)
        }
    }
}
