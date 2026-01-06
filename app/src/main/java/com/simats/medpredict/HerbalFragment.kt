package com.simats.medpredict

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment

import android.widget.TextView
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class HerbalFragment : Fragment() {

    companion object {
        fun newInstance(herbs: List<Herb>): HerbalFragment {
            val fragment = HerbalFragment()
            val bundle = Bundle()
            val json = Gson().toJson(herbs)
            bundle.putString("herbs_json", json)
            fragment.arguments = bundle
            return fragment
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_herbal, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        val json = arguments?.getString("herbs_json")
        val herbs: List<Herb> = if (!json.isNullOrEmpty()) {
            val type = object : TypeToken<List<Herb>>() {}.type
            Gson().fromJson(json, type)
        } else {
            emptyList()
        }

        val rv = view.findViewById<androidx.recyclerview.widget.RecyclerView>(R.id.rvHerbsCarousel)
        if (rv != null) {
            rv.layoutManager = androidx.recyclerview.widget.LinearLayoutManager(context, androidx.recyclerview.widget.LinearLayoutManager.HORIZONTAL, false)
            rv.adapter = HerbsCarouselAdapter(herbs) { herb, pos ->
                updateDetailView(view, herb)
            }
        }

        // Initial Load
        if (herbs.isNotEmpty()) {
            updateDetailView(view, herbs[0])
        }
    }

    private fun updateDetailView(view: View, herb: Herb) {
        view.findViewById<TextView>(R.id.tvDetailHerbName).text = herb.name
        view.findViewById<TextView>(R.id.tvDetailDosha).text = herb.description ?: "Personalized Recommendation"
        
        // Benefits
        val layoutBenefits = view.findViewById<ViewGroup>(R.id.layoutBenefits)
        layoutBenefits.removeAllViews()
        
        val benefitList = herb.benefits?.split(";")?.map { it.trim() } ?: emptyList()
        for (benefit in benefitList) {
            val benefitView = LayoutInflater.from(context).inflate(R.layout.item_benefit, layoutBenefits, false)
            benefitView.findViewById<TextView>(R.id.tvBenefitText).text = benefit
            layoutBenefits.addView(benefitView)
        }

        // Usage
        val usageText = StringBuilder()
        if (!herb.usage_dosage.isNullOrEmpty()) usageText.append("Dosage: ${herb.usage_dosage}\n")
        if (!herb.usage_preparation.isNullOrEmpty()) usageText.append("Preparation: ${herb.usage_preparation}\n")
        if (!herb.usage_time.isNullOrEmpty()) usageText.append("Best Time: ${herb.usage_time}")
        
        view.findViewById<TextView>(R.id.tvUsage).text = if (usageText.isEmpty()) "Standard Ayurvedic usage applies." else usageText.toString()

        // Precautions
        view.findViewById<TextView>(R.id.tvPrecautions).text = herb.precautions ?: "Consult an Ayurvedic practitioner before starting new herbal supplements."
    }
}
