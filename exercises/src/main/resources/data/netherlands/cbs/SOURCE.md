# Statistics Netherlands (CBS)

- **What:** the number of people who lived in every square of 500 by 500 meters of land in the Netherlands, on 1 January 2023: `people.txt`
- **Made by:** [Statistics Netherlands](https://www.cbs.nl), in Dutch *Centraal Bureau voor de Statistiek* (CBS). The outline of the country was made by CBS and [Kadaster](https://www.kadaster.nl), the Dutch Land Registry
- **License:** CC BY 4.0. The full text is in [LICENSE.md](LICENSE.md)
- **How to thank them:** "Source: CBS, and CBS and Kadaster for the outline of the Netherlands."
- **From:** [2026-cbs_vk500_2023_vol.zip](https://download.cbs.nl/vierkant/500/2026-cbs_vk500_2023_vol.zip), one of the [maps with squares](https://www.cbs.nl/nl-nl/dossier/nederland-regionaal/geografische-data/kaart-van-500-meter-bij-500-meter-met-statistieken), and the [outlines of the provinces in 2023](https://service.pdok.nl/cbs/gebiedsindelingen/2023/wfs/v1_0?request=GetCapabilities&service=WFS), both downloaded on 26 December 2026
- **What we changed:** the program [netherlands_heights.py](../../../../../../../tools/netherlands_heights.py) puts the people in rows, in the same order as the [heights](../ahn/SOURCE.md). It reads the squares with [squares.py](../../../../../../../tools/squares.py).
- **Good to know:** CBS rounds the number of people in a square to a multiple of five. If fewer than five people live in a square, CBS doesn't tell how many, so that nobody can find out something about them. In our file, such a square has 0 people. Together, the squares have 17,735,045 people.
