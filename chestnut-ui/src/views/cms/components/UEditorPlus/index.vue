<template>
  <div class="ueditor" style="height: 100%">
    <vue-ueditor-wrap
      v-model="contentHtml"
      :editor-id="editorId"
      :config="editorConfig"
      :editorDependencies="editorDependencies"
      @before-init="handleBeforeInit"
      @ready="handleReady"
      style="height: 660px; overflow-y: scroll; overflow-x: hidden"
    />
    <!-- 素材库 -->
    <!-- <cms-resource-dialog :open.sync="openResourceDialog" :upload-limit="100" :rtype="resourceType" @ok="uploadOk">
    </cms-resource-dialog> -->
    <!-- 栏目选择组件 -->
    <cms-catalog-selector
      :open="openCatalogSelector"
      @ok="handleCatalogSelectorOk"
      @close="handleCatalogSelectorClose"
    ></cms-catalog-selector>
    <!-- 内容选择组件 -->
    <cms-content-selector
      :open="openContentSelector"
      :contentType="contentType"
      @ok="handleContentSelectorOk"
      @close="handleContentSelectorClose"
    ></cms-content-selector>
    <!-- 第三方视频 -->
    <cms-third-video :open.sync="openThirdVideoDialog" @ok="handleThirdVideoDialogOk"></cms-third-video>
    <!-- 百度地图 -->
    <cms-baidu-map :open.sync="openBaiduMapDialog" @ok="handleBaiduMapDialogOk"></cms-baidu-map>

    <!-- 图片和文件类型 dialog  -->
    <resource-upload-file
      @ok="uploadOk"
      :open.sync="openFileDialog"
      :uploadType="uploadType"
      :limit="false"
      ref="uploadFile"
    ></resource-upload-file>
    <!-- 音频和视频类型 dialog  -->
    <resource-upload-video
      @ok="uploadOk"
      :open.sync="openVideoDialog"
      :uploadType="uploadType"
      :limit="false"
      ref="uploadVideo"
    ></resource-upload-video>
    <!-- 资源库dialog -->
    <resources-dialog
      @ok="uploadOk"
      :open.sync="openResourceDialog"
      :uploadType="uploadType"
      :sizeType="sizeType"
      ref="uploadImages"
    ></resources-dialog>
  </div>
</template>

<script>
  import VueUEditorWrap from '@/components/UEditorWrap'
  import CMSCatalogSelector from '@/views/cms/contentcore/catalogSelector'
  import CMSContentSelector from '@/views/cms/contentcore/contentSelector'
  import CMSResourceDialog from '@/views/cms/contentcore/resourceDialog'
  import CMSUeditorThirdVideo from './thrid-video'
  import CMSUeditorBaiduMap from './baidu-map'
  import { checkSensitiveWords } from '@/api/word/sensitiveWord'
  import { checkFallibleWords } from '@/api/word/errorProneWord'

  import resourceUploadFile from '@/views/cms/contentcore/resourceUploadFile'
  import resourceUploadVideo from '@/views/cms/contentcore/resourceUploadVideo'
  import resourcesDialog from '@/views/cms/contentcore/contentEditorResourcesDialog'

  import { getResourceClassId } from '@/api/contentcore/resourceClass'

  const UE_HOME = '/UEditorPlus/'

  let htmlSvg =
    '<svg t="1709188387809" class="icon" viewBox="0 0 1024 1024" version="1.1" xmlns="http://www.w3.org/2000/svg" p-id="13399" width="20" height="20"><path d="M901.632 926.72c0 12.8-5.12 25.088-14.336 34.304-9.216 9.216-21.504 14.336-34.304 14.336H170.496c-12.8 0-25.6-5.12-34.304-14.336-9.216-9.216-14.336-21.504-14.336-34.304V48.64c0-12.8 5.12-25.6 14.336-34.304C144.896 5.12 157.696 0 170.496 0h418.816c12.8 0 25.6 5.12 34.816 14.336l263.68 263.68c9.216 9.216 14.336 21.504 14.336 34.816V926.72z" fill="#EBECF0" p-id="13400"></path><path d="M901.632 926.72v48.64c0 12.8-5.12 25.6-14.336 34.304-9.216 9.216-21.504 14.336-34.304 14.336H170.496c-27.136 0-48.64-22.016-48.64-48.64V926.72c0 12.8 5.12 25.088 14.336 34.304 9.216 9.216 21.504 14.336 34.304 14.336h682.496c27.136 0 48.64-22.016 48.64-48.64z" fill="#C1C7D0" p-id="13401"></path><path d="M24.064 536.576h975.36v243.712c0 27.136-22.016 48.64-48.64 48.64H73.216c-12.8 0-25.6-5.12-34.304-14.336-9.216-9.216-14.336-21.504-14.336-34.816v-243.2z" fill="#47B347" p-id="13402"></path><path d="M121.856 536.576V438.784L24.064 536.576h97.792z m779.776 0l1.024-97.792 97.28 97.792h-98.304z" fill="#2A932A" p-id="13403"></path><path d="M901.632 312.832v6.656h-263.68c-27.136 0-48.64-22.016-48.64-48.64V0c12.8 0 25.6 5.12 34.816 14.336l264.192 263.68c8.704 9.216 13.824 21.504 13.312 34.816z" fill="#C1C7D0" p-id="13404"></path><path d="M228.352 715.776l-30.72 53.248H127.488L194.56 670.72l-60.416-90.624h69.632l26.624 48.128 27.648-48.128H327.68L263.168 670.72 327.68 769.536H258.048l-29.696-53.76zM497.664 769.536H349.696v-188.928h62.464v144.896h85.504v44.032zM680.448 634.88h-58.368c-0.512-6.144-3.584-10.24-9.216-12.288-3.584-2.56-8.704-4.096-15.36-4.096-13.824 0-20.48 3.584-20.48 11.264 0 6.656 12.288 13.312 36.864 19.456 48.128 11.776 72.192 31.744 72.192 59.392-1.536 41.984-30.72 62.976-88.576 63.488-50.176-2.048-78.336-22.528-84.48-61.44h59.392c2.048 6.656 5.632 11.776 10.24 15.36 4.608 2.56 10.752 4.096 17.408 4.096 17.92 0 26.624-4.608 26.624-13.312 0-7.68-11.776-13.824-35.84-19.456-48.64-11.776-73.216-32.256-73.216-61.44 1.536-38.912 28.672-59.392 81.408-60.416 48.128 0.512 75.264 19.968 81.408 59.392zM796.672 715.776l-30.72 53.248H696.32l66.56-98.816-60.416-90.624h70.144l26.624 48.128 27.648-48.128h69.632L831.488 670.72l64.512 98.816h-69.632l-29.696-53.76z" fill="#FFFFFF" p-id="13405"></path></svg>'
  let pdfSvg =
    '<svg t="1709191094061" class="icon" viewBox="0 0 1024 1024" version="1.1" xmlns="http://www.w3.org/2000/svg" p-id="17803" width="20" height="20"><path d="M901.850593 926.476283a48.761858 48.761858 0 0 1-48.761859 48.761859H170.422718a48.761858 48.761858 0 0 1-48.761858-48.761859V48.762834a48.761858 48.761858 0 0 1 48.761858-48.761859h418.864363a48.761858 48.761858 0 0 1 34.620919 14.140939l263.801654 263.801654a48.761858 48.761858 0 0 1 14.140939 34.620919V926.476283z" fill="#EBECF0" p-id="17804"></path><path d="M901.850593 926.476283v48.761859a48.761858 48.761858 0 0 1-48.761859 48.761858H170.422718a48.761858 48.761858 0 0 1-48.761858-48.761858v-48.761859a48.761858 48.761858 0 0 0 48.761858 48.761859h682.666016a48.761858 48.761858 0 0 0 48.761859-48.761859z" fill="#C1C7D0" p-id="17805"></path><path d="M24.137143 536.381417h975.237166v243.809291a48.761858 48.761858 0 0 1-48.761858 48.761859H72.899001a48.761858 48.761858 0 0 1-48.761858-48.761859v-243.809291z" fill="#FF5630" p-id="17806"></path><path d="M121.66086 536.381417V438.8577l-97.523717 97.523717h97.523717zM901.850593 536.381417l0.975237-97.523717 97.036098 97.523717H901.850593z" fill="#DE350B" p-id="17807"></path><path d="M267.946434 585.143275h84.845634a57.051374 57.051374 0 0 1 41.935198 15.603795 55.1009 55.1009 0 0 1 16.091413 40.959961 55.588518 55.588518 0 0 1-16.091413 40.959961 59.001849 59.001849 0 0 1-43.398054 16.091413h-48.761858v76.556118H267.946434z m32.670446 81.919922h43.885672a42.422817 42.422817 0 0 0 25.843785-6.339041 23.893311 23.893311 0 0 0 7.801897-19.992362q0-24.868548-32.670445-24.868548h-44.860909zM434.71199 588.068987H511.755726a73.142787 73.142787 0 0 1 58.51423 25.356166 100.937047 100.937047 0 0 1 21.942836 68.266602 110.689418 110.689418 0 0 1-20.967599 69.729457A71.679932 71.679932 0 0 1 511.755726 780.190708H434.71199z m32.670445 158.963658H511.755726a43.398054 43.398054 0 0 0 36.083775-17.066651A75.093262 75.093262 0 0 0 560.517584 682.666992a70.704695 70.704695 0 0 0-13.65332-48.761859 48.761858 48.761858 0 0 0-37.546631-16.579031h-41.935198zM755.565018 618.788957h-100.937047v45.348529H755.565018v31.207589h-100.937047v81.919922h-32.670445v-190.171248H755.565018z" fill="#FFFFFF" p-id="17808"></path><path d="M901.850593 312.564487v6.82666h-263.801654a48.761858 48.761858 0 0 1-48.761858-48.761858V0.000975a48.761858 48.761858 0 0 1 34.620919 14.140939l264.289272 263.801654a48.761858 48.761858 0 0 1 13.653321 34.620919z" fill="#C1C7D0" p-id="17809"></path></svg>'
  let pptSvg =
    '<svg t="1709191122585" class="icon" viewBox="0 0 1024 1024" version="1.1" xmlns="http://www.w3.org/2000/svg" p-id="19948" width="20" height="20"><path d="M145.6 0C100.8 0 64 36.8 64 81.6v860.8C64 987.2 100.8 1024 145.6 1024h732.8c44.8 0 81.6-36.8 81.6-81.6V324.8L657.6 0h-512z" fill="#E34221" p-id="19949"></path><path d="M960 326.4v16H755.2s-100.8-20.8-99.2-108.8c0 0 4.8 92.8 97.6 92.8H960z" fill="#DC3119" p-id="19950"></path><path d="M657.6 0v233.6c0 25.6 17.6 92.8 97.6 92.8H960L657.6 0z" fill="#FFFFFF" p-id="19951"></path><path d="M304 784h-54.4v67.2c0 6.4-4.8 11.2-11.2 11.2-6.4 0-12.8-4.8-12.8-11.2V686.4c0-9.6 8-17.6 17.6-17.6H304c38.4 0 59.2 25.6 59.2 57.6S340.8 784 304 784z m-3.2-94.4h-51.2v73.6h51.2c22.4 0 38.4-16 38.4-36.8 0-22.4-16-36.8-38.4-36.8zM480 784h-54.4v67.2c0 6.4-4.8 11.2-11.2 11.2-6.4 0-11.2-4.8-11.2-11.2V686.4c0-9.6 6.4-17.6 16-17.6H480c38.4 0 59.2 25.6 59.2 57.6S518.4 784 480 784z m-3.2-94.4h-49.6v73.6h49.6c22.4 0 38.4-16 38.4-36.8 0-22.4-16-36.8-38.4-36.8z m225.6 0h-52.8v161.6c0 6.4-4.8 11.2-11.2 11.2-6.4 0-12.8-4.8-12.8-11.2V689.6h-51.2c-6.4 0-11.2-4.8-11.2-11.2 0-4.8 4.8-9.6 11.2-9.6h128c6.4 0 11.2 4.8 11.2 11.2 0 4.8-4.8 9.6-11.2 9.6z" fill="#FFFFFF" p-id="19952"></path></svg>'
  let excelSvg =
    '<svg t="1709191141788" class="icon" viewBox="0 0 1024 1024" version="1.1" xmlns="http://www.w3.org/2000/svg" p-id="21031" width="20" height="20"><path d="M901.851653 926.484607a48.255937 48.255937 0 0 1-14.274541 34.442195 48.844737 48.844737 0 0 1-34.457555 14.279661H170.419644a48.220097 48.220097 0 0 1-34.457555-14.279661 48.844737 48.844737 0 0 1-14.279662-34.442195V48.846068a48.317377 48.317377 0 0 1 14.279662-34.467795A48.844737 48.844737 0 0 1 170.419644 0.001331h418.800096a48.742337 48.742337 0 0 1 34.662355 14.131182l263.858857 263.910057a48.844737 48.844737 0 0 1 14.110701 34.667475z" fill="#EBECF0" p-id="21032"></path><path d="M901.851653 926.484607v48.767936a48.317377 48.317377 0 0 1-14.274541 34.467796 48.844737 48.844737 0 0 1-34.457555 14.279661H170.419644a48.844737 48.844737 0 0 1-48.788417-48.844737v-48.721856a48.204737 48.204737 0 0 0 14.279662 34.442195 48.844737 48.844737 0 0 0 34.457555 14.279661h682.648713a48.844737 48.844737 0 0 0 48.773056-48.783296z" fill="#C1C7D0" p-id="21033"></path><path d="M24.167034 536.423034h975.153932v243.849923a48.921536 48.921536 0 0 1-48.721856 48.844736H73.011771a48.342977 48.342977 0 0 1-34.467796-14.274541 48.844737 48.844737 0 0 1-14.376941-34.570195z" fill="#0AC905" p-id="21034"></path><path d="M121.733627 536.412794V438.856441L24.167034 536.412794z m780.118026 0l0.926719-97.556353 97.039234 97.556353z" fill="#168E2D" p-id="21035"></path><path d="M901.851653 312.628125v6.860791h-263.833257a48.844737 48.844737 0 0 1-48.844736-48.844737V0.001331a48.732097 48.732097 0 0 1 34.662355 14.115822l264.268456 263.751337a49.459136 49.459136 0 0 1 13.701102 34.754515z" fill="#C1C7D0" p-id="21036"></path><path d="M265.190721 764.037458H136.346088v-153.94284h126.335836v35.978193H187.382182v21.749732h63.590317v35.973073h-63.590317v24.268769h77.808539zM358.05716 720.532875l-25.098207 43.504583H276.065587l54.384569-80.322456-49.366976-73.620384h56.893366l21.754852 39.321549 22.589411-39.321549h56.888246L386.508963 683.725242l52.705212 80.317336H382.320809zM599.843726 668.662222h-47.682498q-3.353596-24.268768-27.612124-25.103327-27.612124 0.839679-28.446683 45.178821 0 41.845706 30.120921 41.830345 22.584291 0 25.937886-25.932766h48.522177q-8.376309 59.417523-73.625505 61.91096-78.648218-2.508797-81.151894-79.482777 4.177915-76.124061 76.96886-81.151894 69.43735 0.839679 76.96886 62.750638zM752.112328 764.037458h-128.844633v-153.94284h126.335836v35.978193H674.303789v21.749732h63.590317v35.973073H674.303789v24.268769h77.808539zM897.694219 764.037458H777.215655v-153.94284h51.036094v117.964647h69.44247z" fill="#FFFFFF" p-id="21037"></path></svg>'
  let wordSvg =
    '<svg t="1709191161149" class="icon" viewBox="0 0 1024 1024" version="1.1" xmlns="http://www.w3.org/2000/svg" p-id="22098" width="20" height="20"><path d="M901.08928 925.3888a48.13824 48.13824 0 0 1-14.24896 34.38592 48.77312 48.77312 0 0 1-34.38592 14.24896H171.07456a48.13824 48.13824 0 0 1-34.3808-14.24896 48.74752 48.74752 0 0 1-14.24896-34.38592V49.42336a48.18944 48.18944 0 0 1 14.24896-34.40128A48.74752 48.74752 0 0 1 171.07456 0.77824h417.9968a48.5888 48.5888 0 0 1 34.59072 14.09024l263.3472 263.33184a48.68096 48.68096 0 0 1 14.08 34.59072z" fill="#EBECF0" p-id="22099"></path><path d="M901.08928 925.3888v48.68608a48.18944 48.18944 0 0 1-14.24896 34.39616 48.77312 48.77312 0 0 1-34.38592 14.24896H171.07456a48.70656 48.70656 0 0 1-48.68096-48.69632v-48.63488a48.13824 48.13824 0 0 0 14.24384 34.38592 48.74752 48.74752 0 0 0 34.38592 14.24896h681.32864a48.81408 48.81408 0 0 0 48.68608-48.68608z" fill="#C1C7D0" p-id="22100"></path><path d="M25.11872 536.09472h973.24544v243.33824a48.81408 48.81408 0 0 1-48.61952 48.68096H73.81504a48.18944 48.18944 0 0 1-34.39616-14.24384 48.74752 48.74752 0 0 1-14.24896-34.38592z" fill="#317BFF" p-id="22101"></path><path d="M122.496 536.08448V438.71744L25.11872 536.08448z m778.59328 0l0.93184-97.36704 96.86016 97.36704z" fill="#234AE8" p-id="22102"></path><path d="M901.08928 312.73984v6.84032h-263.3216a48.6912 48.6912 0 0 1-48.6912-48.68096V0.72704a48.5888 48.5888 0 0 1 34.5856 14.09024l263.76192 263.22944a49.3312 49.3312 0 0 1 13.66528 34.69312z" fill="#C1C7D0" p-id="22103"></path><path d="M259.67616 606.58176l19.7888 102.54848 18.8928-102.5536h52.1728l-40.47872 165.52448H256.0768l-18.8928-96.25088h-0.90112l-18.88768 96.25088H164.32128l-41.37984-165.51936h53.07392l17.99168 102.54848h0.90112l19.7888-102.5536zM447.68256 602.0864q81.8432 3.60448 87.25504 86.35392-3.6096 82.77504-87.25504 86.35904-83.6608-2.69824-86.35904-87.26016 4.49024-80.95232 86.35904-85.4528z m0 40.47872q-30.59712 0.90624-32.384 45.8752 1.792 46.78656 32.384 47.67744 32.384-0.89088 33.28-47.67744-1.81248-45.8752-33.28-45.8752zM628.49024 714.53184h-16.18944V772.096h-53.96992v-165.51936h78.2592q76.4416-1.792 72.8576 46.77632-0.896 32.38912-27.88864 40.48384 30.5664 6.2976 28.78976 44.07296v7.19872q-0.90112 24.28416 5.4016 21.59104v5.39648h-54.88128q-2.68288-5.4016-2.688-28.78464 3.584-31.47776-29.69088-28.78464z m-16.18944-69.26848v32.384h21.59104q26.9824 0.90624 26.07616-15.29344-0.896-16.18944-22.4768-17.09056zM809.29792 772.096h-71.0656v-165.51424h72.86784q85.4528 0.90624 86.35904 79.16544 0 86.35392-88.16128 86.35392z m-17.08544-126.83264v88.15616h11.68896q38.66624 0 38.67648-44.9792 2.70336-46.76096-39.5776-43.17696z" fill="#FFFFFF" p-id="22104"></path></svg>'
  let xlsxSvg =
    '<svg t="1709191204759" class="icon" viewBox="0 0 1024 1024" version="1.1" xmlns="http://www.w3.org/2000/svg" p-id="23199" width="20" height="20"><path d="M901.632 926.72c0 12.8-5.12 25.088-14.336 34.304-9.216 9.216-21.504 14.336-34.304 14.336H170.496c-12.8 0-25.6-5.12-34.304-14.336-9.216-9.216-14.336-21.504-14.336-34.304V48.64c0-12.8 5.12-25.6 14.336-34.304C144.896 5.12 157.696 0 170.496 0h418.816c12.8 0 25.6 5.12 34.816 14.336l263.68 263.68c9.216 9.216 14.336 21.504 14.336 34.816V926.72z" fill="#EBECF0" p-id="23200"></path><path d="M901.632 926.72v48.64c0 12.8-5.12 25.6-14.336 34.304-9.216 9.216-21.504 14.336-34.304 14.336H170.496c-27.136 0-48.64-22.016-48.64-48.64V926.72c0 12.8 5.12 25.088 14.336 34.304 9.216 9.216 21.504 14.336 34.304 14.336h682.496c27.136 0 48.64-22.016 48.64-48.64z" fill="#C1C7D0" p-id="23201"></path><path d="M24.064 536.576h975.36v243.712c0 27.136-22.016 48.64-48.64 48.64H73.216c-12.8 0-25.6-5.12-34.304-14.336-9.216-9.216-14.336-21.504-14.336-34.816v-243.2z" fill="#47B347" p-id="23202"></path><path d="M121.856 536.576V438.784L24.064 536.576h97.792z m779.776 0l1.024-97.792 97.28 97.792h-98.304z" fill="#2A932A" p-id="23203"></path><path d="M901.632 312.832v6.656h-263.68c-27.136 0-48.64-22.016-48.64-48.64V0c12.8 0 25.6 5.12 34.816 14.336l264.192 263.68c8.704 9.216 13.824 21.504 13.312 34.816z" fill="#C1C7D0" p-id="23204"></path><path d="M228.352 715.776l-30.72 53.248H127.488L194.56 670.72l-60.416-90.624h69.632l26.624 48.128 27.648-48.128H327.68L263.168 670.72 327.68 769.536H258.048l-29.696-53.76zM497.664 769.536H349.696v-188.928h62.464v144.896h85.504v44.032zM680.448 634.88h-58.368c-0.512-6.144-3.584-10.24-9.216-12.288-3.584-2.56-8.704-4.096-15.36-4.096-13.824 0-20.48 3.584-20.48 11.264 0 6.656 12.288 13.312 36.864 19.456 48.128 11.776 72.192 31.744 72.192 59.392-1.536 41.984-30.72 62.976-88.576 63.488-50.176-2.048-78.336-22.528-84.48-61.44h59.392c2.048 6.656 5.632 11.776 10.24 15.36 4.608 2.56 10.752 4.096 17.408 4.096 17.92 0 26.624-4.608 26.624-13.312 0-7.68-11.776-13.824-35.84-19.456-48.64-11.776-73.216-32.256-73.216-61.44 1.536-38.912 28.672-59.392 81.408-60.416 48.128 0.512 75.264 19.968 81.408 59.392zM796.672 715.776l-30.72 53.248H696.32l66.56-98.816-60.416-90.624h70.144l26.624 48.128 27.648-48.128h69.632L831.488 670.72l64.512 98.816h-69.632l-29.696-53.76z" fill="#FFFFFF" p-id="23205"></path></svg>'
  let txtSvg =
    '<svg t="1709191219434" class="icon" viewBox="0 0 1024 1024" version="1.1" xmlns="http://www.w3.org/2000/svg" p-id="24248" width="20" height="20"><path d="M0 0h1024v1024H0z" fill-opacity="0" p-id="24249"></path><path d="M704 0H192c-38.4 0-64 25.6-64 64v320h576c38.4 0 64 25.6 64 64v416c0 38.4-25.6 64-64 64H128v32c0 38.4 25.6 64 64 64h768c38.4 0 64-25.6 64-64V320L704 0z" fill="#EAEAEA" p-id="24250"></path><path d="M704 0v256c0 38.4 25.6 64 64 64h256L704 0z" fill="#434854" p-id="24251"></path><path d="M768 320l256 256V320z" opacity=".1" p-id="24252"></path><path d="M704 832c0 19.2-12.8 32-32 32H32c-19.2 0-32-12.8-32-32V480c0-19.2 12.8-32 32-32h640c19.2 0 32 12.8 32 32v352z" fill="#A7A8FF" p-id="24253"></path><path d="M588.8 544h-128c-6.4 0-12.8 6.4-12.8 19.2s6.4 12.8 12.8 12.8H512v179.2c0 6.4 6.4 12.8 12.8 12.8s12.8-6.4 12.8-12.8V576h51.2c6.4 0 12.8-6.4 12.8-12.8s0-19.2-12.8-19.2z m-211.2 6.4c6.4-6.4 19.2-6.4 25.6-6.4 6.4 0 6.4 6.4 6.4 6.4v12.8l-51.2 83.2L416 736v12.8c0 6.4-6.4 6.4-6.4 12.8-12.8 6.4-19.2 6.4-25.6 0l-51.2-76.8-44.8 76.8c-6.4 6.4-12.8 6.4-25.6 6.4-6.4 0-6.4-6.4-6.4-6.4v-12.8l57.6-89.6-51.2-89.6v-12.8c0-6.4 6.4-6.4 6.4-6.4 6.4-6.4 19.2 0 25.6 6.4l44.8 70.4 38.4-76.8zM204.8 544c6.4 0 12.8 6.4 12.8 12.8s0 19.2-12.8 19.2H160v179.2c0 6.4-6.4 12.8-12.8 12.8s-19.2-6.4-19.2-12.8V576H76.8c-6.4 0-12.8-6.4-12.8-12.8s6.4-12.8 12.8-12.8h128z" fill="#FFFFFF" p-id="24254"></path></svg>'
  export default {
    name: 'UEditorPlus',
    props: {
      /* 编辑器的内容 */
      value: {
        type: String,
        default: '',
      },
      /* 默认高度 */
      height: {
        type: Number,
        default: 500,
      },
      editorId: {
        type: String,
        default: 'ueditor',
      },
      configs: {
        type: Object,
        default: () => ({}),
      },
    },
    components: {
      'vue-ueditor-wrap': VueUEditorWrap,
      'cms-catalog-selector': CMSCatalogSelector,
      'cms-content-selector': CMSContentSelector,
      'cms-resource-dialog': CMSResourceDialog,
      'cms-third-video': CMSUeditorThirdVideo,
      'cms-baidu-map': CMSUeditorBaiduMap,
      resourceUploadFile,
      resourceUploadVideo,
      resourcesDialog,
    },
    computed: {
      styles() {
        let style = {}
        if (this.height) {
          style.minHeight = `${this.height}px;`
        }
        return style
      },
    },
    watch: {
      contentHtml(newV) {
        this.$emit('input', newV)
      },
      value(newV) {
        this.contentHtml = newV
      },
    },
    created() {
      this.init()
    },
    beforeDestroy() {},
    data() {
      return {
        contentHtml: '',
        editorDependencies: [
          'ueditor.config.js',
          'ueditor.all.js',
          'xiumi/xiumi-ue-dialog-v5.js',
          'xiumi/xiumi-ue-v5.css',
        ],
        editorConfig: {
          UEDITOR_HOME_URL: UE_HOME,
          serverUrl: undefined,
          catchRemoteImageEnable: false, // 自动下载远程图片
          maximumWords: 10000, // 最大字数
          initialFrameHeight: this.height, // 初始高度
          autoSaveEnable: false, // 自动保存
          enableDragUpload: false,
          enablePasteUpload: false,
          imagePopup: false, // 关闭默认图片选择快捷工具栏
          pageBreakTag: '__XY_UEDITOR_PAGE_BREAK__',
          iframeCssUrlsAddition: [UE_HOME + 'themes/placeholder.css'],
          lang: this.$i18n.locale ? this.$i18n.locale.toLowerCase() : 'zh-cn',
          langPath: UE_HOME + 'lang/',
          iframeUrlMap: {
            anchor: UE_HOME + 'dialogs/anchor/anchor.html?20220503',
            link: UE_HOME + 'dialogs/link/link.html?20220503',
            spechars: UE_HOME + 'dialogs/spechars/spechars.html?20220503',
            searchreplace: UE_HOME + 'dialogs/searchreplace/searchreplace.html?20220503',
            insertvideo: UE_HOME + 'dialogs/video/video.html?20220503',
            help: UE_HOME + 'dialogs/help/help.html?20220503',
            preview: UE_HOME + 'dialogs/preview/preview.html?20220503',
            emotion: UE_HOME + 'dialogs/emotion/emotion.html?20220503',
            wordimage: UE_HOME + 'dialogs/wordimage/wordimage.html?20220902',
            formula: UE_HOME + 'dialogs/formula/formula.html?20220902',
            attachment: UE_HOME + 'dialogs/attachment/attachment.html?20220503',
            insertframe: UE_HOME + 'dialogs/insertframe/insertframe.html?20220503',
            edittip: UE_HOME + 'dialogs/table/edittip.html?20220503',
            edittable: UE_HOME + 'dialogs/table/edittable.html?20220503',
            edittd: UE_HOME + 'dialogs/table/edittd.html?20220503',
            scrawl: UE_HOME + 'dialogs/scrawl/scrawl.html?20220503',
            template: UE_HOME + 'dialogs/template/template.html?20220503',
            background: UE_HOME + 'dialogs/background/background.html?20220503',
            map: UE_HOME + 'dialogs/map/map.html?20220503',
          },
          toolbars: [
            [
              // "fullscreen",   // 全屏
              // "source",       // 源代码
              'undo', // 撤销
              'redo', // 重做
              '|',
              'removeformat', // 清除格式
              'autotypeset', //自动排版
              'pasteplain', // 纯文本粘贴模式
              'formatmatch', // 格式刷
              '|',
              'bold', // 加粗
              'italic', // 斜体
              'underline', // 下划线
              'strikethrough', // 删除线
              'forecolor', // 字体颜色
              'backcolor', // 背景色
              '|',
              'paragraph', // 段落格式
              'fontfamily', // 字体
              'fontsize', // 字号
              'searchreplace', // 查询替换
              '|',
              'indent', // 首行缩进
              'justifyleft', // 居左对齐
              'justifycenter', // 居中对齐
              'justifyright', // 右对齐F
              'justifyjustify', // 两端对齐
              '|',
              'link', // 超链接
              'unlink', // 取消链接
              '|',
              'insertorderedlist', // 有序列表
              'insertunorderedlist', // 无序列表
              '|',
              'rowspacingtop', // 段前距
              'rowspacingbottom', // 段后距
              'lineheight', // 行间距
              '|',
              'xy-image', // 图片上传
              'xy-resource-images', // 资源库选择图片上传
              // 'insertimage', // 多图上传
              'xy-file', // 附件上传
              'xy-resource-files', // 资源库选择附件上传
              // 选择附件
              'xy-video', //视频
              'xy-audio', //音频

              // 插入动画
              // 图库
              '|',
              'xy-baidu-map', // 百度地图
              'pagebreak', // 分页
              '|',
              'inserttable', // 插入表格
              // 表格左对齐
              // 表格居中
              // 表格右对齐
              '|',
              'template', // 模板
            ],
            [
              'autotypeset', //自动排版
              'indent', // 首行缩进
              // 清除空行
              'pasteplain', // 纯文本粘贴模式
              '|',
              'xy-catalog', // 栏目链接
              'xy-content-new', // 文章链接
              // 热链
              '|',
              // 半角
              // 全角
              // 提取摘要
              // 'xy-resource',
              // 'xy-content', // 文章链接
              // 'attachment', // 附件
              // "fontborder",   // 字符边框
              // "superscript",  // 上标
              // "subscript",    // 下标
              // "blockquote",   // 引用
              // "selectall",    // 全选
              // "cleardoc",     // 清空文档
              // "emotion",             // 表情
              // "customstyle",         // 自定义标题
              // "directionalityltr",   // 从左向右输入
              // "directionalityrtl",   // 从右向左输入
              // "touppercase",         // 字母大写
              // "tolowercase",         // 字母小写
              // "anchor",              // 锚点
              // "imagenone",           // 图片默认
              // "imageleft",           // 图片左浮动
              // "imageright",          // 图片右浮动
              // "imagecenter",         // 图片居中
              // // "scrawl",              // 涂鸦
              // "xy-third-video",         // 视频
              // "xy-check-word",
              // // "insertframe",         // 插入Iframe
              // "insertcode",          // 插入代码
              // "pagebreak",           // 分页
              // "background",          // 背景
              // "formula",             // 公式
              // "horizontal",          // 分隔线
              // "date",                // 日期
              // "time",                // 时间
              // "spechars",            // 特殊字符
              // "deletetable",         // 删除表格
              // "insertparagraphbeforetable",     // 表格前插入行
              // "insertrow",           // 前插入行
              // "deleterow",           // 删除行
              // "insertcol",           // 前插入列
              // "deletecol",           // 删除列
              // "mergecells",          // 合并多个单元格
              // "mergeright",          // 右合并单元格
              // "mergedown",           // 下合并单元格
              // "splittocells",        // 完全拆分单元格
              // "splittorows",         // 拆分成行
              // "splittocols",         // 拆分成列
              // "xiumi-dialog",
            ],
            // [
            //   "fullscreen",   // 全屏
            //   "source",       // 源代码
            //   "|",
            //   "undo",         // 撤销
            //   "redo",         // 重做
            //   "|",
            //   "bold",         // 加粗
            //   "italic",       // 斜体
            //   "underline",    // 下划线
            //   "fontborder",   // 字符边框
            //   "strikethrough",// 删除线
            //   "superscript",  // 上标
            //   "subscript",    // 下标
            //   "removeformat", // 清除格式
            //   "formatmatch",  // 格式刷
            //   "autotypeset",  // 自动排版
            //   "blockquote",   // 引用
            //   "pasteplain",   // 纯文本粘贴模式
            //   "|",
            //   "forecolor",    // 字体颜色
            //   "backcolor",    // 背景色
            //   "insertorderedlist",   // 有序列表
            //   "insertunorderedlist", // 无序列表
            //   "selectall",    // 全选
            //   "cleardoc",     // 清空文档
            //   "|",
            //   "rowspacingtop",// 段前距
            //   "rowspacingbottom",    // 段后距
            //   "lineheight",          // 行间距
            //   "|",
            //   "emotion",             // 表情
            //   "customstyle",         // 自定义标题
            //   "paragraph",           // 段落格式
            //   "fontfamily",          // 字体
            //   "fontsize",            // 字号
            //   "|",
            //   "directionalityltr",   // 从左向右输入
            //   "directionalityrtl",   // 从右向左输入
            //   "indent",              // 首行缩进
            //   "|",
            //   "justifyleft",         // 居左对齐
            //   "justifycenter",       // 居中对齐
            //   "justifyright",
            //   "justifyjustify",      // 两端对齐
            //   "|",
            //   "touppercase",         // 字母大写
            //   "tolowercase",         // 字母小写
            //   "|",
            //   "link",                // 超链接
            //   "unlink",              // 取消链接
            //   "anchor",              // 锚点
            //   "|",
            //   "imagenone",           // 图片默认
            //   "imageleft",           // 图片左浮动
            //   "imageright",          // 图片右浮动
            //   "imagecenter",         // 图片居中
            //   "|",
            //   // "scrawl",              // 涂鸦
            //   "xy-third-video",         // 视频
            //   'xy-resource',
            //   'xy-content',
            //   "xy-check-word",
            //   // "insertframe",         // 插入Iframe
            //   "xy-baidu-map",        // 百度地图
            //   "insertcode",          // 插入代码
            //   "pagebreak",           // 分页
            //   "template",            // 模板
            //   "background",          // 背景
            //   "formula",             // 公式
            //   "|",
            //   "horizontal",          // 分隔线
            //   "date",                // 日期
            //   "time",                // 时间
            //   "spechars",            // 特殊字符
            //   "|",
            //   "inserttable",         // 插入表格
            //   "deletetable",         // 删除表格
            //   "insertparagraphbeforetable",     // 表格前插入行
            //   "insertrow",           // 前插入行
            //   "deleterow",           // 删除行
            //   "insertcol",           // 前插入列
            //   "deletecol",           // 删除列
            //   "mergecells",          // 合并多个单元格
            //   "mergeright",          // 右合并单元格
            //   "mergedown",           // 下合并单元格
            //   "splittocells",        // 完全拆分单元格
            //   "splittorows",         // 拆分成行
            //   "splittocols",         // 拆分成列
            //   "|",
            //   "searchreplace",       // 查询替换
            //   "xiumi-dialog",
            //   'xy-image', // 图片上传
            //   'xy-resource-images', // 资源库选择图片上传
            //   // 'insertimage', // 多图上传
            //   'xy-file', // 附件上传
            //   'xy-resource-files', // 资源库选择附件上传
            //   // 选择附件
            //   'xy-video', //视频
            //   'xy-audio', //音频
            // ],
          ],
        },
        openResourceDialog: false,
        resourceType: 'image',
        openThirdVideoDialog: false,
        openCatalogSelector: false,
        openContentSelector: false,
        openBaiduMapDialog: false,
        contentType: '',
        openFileDialog: false,
        openVideoDialog: false,
        openResourceDialog: false,
        uploadType: '',
        sizeType: 0,
      }
    },
    methods: {
      init() {
        Object.keys(this.configs).forEach(key => {
          this.editorConfig[key] = this.configs[key]
        })
      },
      handleBeforeInit(editorId) {
        // console.log('ueditor-plus.before-init', editorId)
        this.addXyContentButton(editorId)
        this.addXyResourceButton(editorId)
        this.addThirdVideoButton(editorId)
        this.addXyWordCheckButton(editorId)
        this.addBaiduMapButton(editorId)
        // 拆分栏目、文章、视频、单图
        this.addXySplitCatalogButton(editorId)
        this.addXySplitContentButton(editorId)
        this.addXySplitVideoButton(editorId)
        this.addXySplitImageButton(editorId)
        this.addXySplitFileButton(editorId)
        this.addXySplitAudioButton(editorId)
        this.addResourceImages(editorId)
        this.addResourceFiles(editorId)
      },
      handleReady(editorInstance) {
        // console.log('ueditor-plus.ready: ' + editorInstance.key, editorInstance)
        this.addPopup(editorInstance)
      },
      addPopup(editor) {
        var domUtils = baidu.editor.dom.domUtils
        var popup = new baidu.editor.ui.Popup({
          editor: editor,
          content: '',
          className: 'edui-bubble',
          _onEditButtonClick: function () {
            this.hide()
            editor.ui._dialogs.linkDialog.open()
          },
          _onImgEditButtonClick: function (name) {
            this.hide()
            if (name == 'xy-resource') {
              editor.execCommand('xy-resource', 'image')
            } else {
              editor.ui._dialogs[name] && editor.ui._dialogs[name].open()
            }
          },
          _onImgSetFloat: function (value) {
            this.hide()
            editor.execCommand('imagefloat', value)
          },
          _setIframeAlign: function (value) {
            var frame = popup.anchorEl
            var newFrame = frame.cloneNode(true)
            switch (value) {
              case -2:
                newFrame.setAttribute('align', '')
                break
              case -1:
                newFrame.setAttribute('align', 'left')
                break
              case 1:
                newFrame.setAttribute('align', 'right')
                break
            }
            frame.parentNode.insertBefore(newFrame, frame)
            domUtils.remove(frame)
            popup.anchorEl = newFrame
            popup.showAnchor(popup.anchorEl)
          },
          _updateIframe: function () {
            var frame = (editor._iframe = popup.anchorEl)
            if (domUtils.hasClass(frame, 'ueditor_baidumap')) {
              editor.selection.getRange().selectNode(frame).select()
              editor.ui._dialogs.mapDialog.open()
              popup.hide()
            } else {
              editor.ui._dialogs.insertframeDialog.open()
              popup.hide()
            }
          },
          _onRemoveButtonClick: function (cmdName) {
            editor.execCommand(cmdName)
            this.hide()
          },
          queryAutoHide: function (el) {
            if (el && el.ownerDocument == editor.document) {
              if (el.tagName.toLowerCase() == 'img' || domUtils.findParentByTagName(el, 'a', true)) {
                return el !== popup.anchorEl
              }
            }
            return baidu.editor.ui.Popup.prototype.queryAutoHide.call(this, el)
          },
        })
        popup.render()
        editor.addListener('mouseover', function (t, evt) {
          evt = evt || window.event
          var el = evt.target || evt.srcElement
          if (editor.ui._dialogs.insertframeDialog && /iframe/gi.test(el.tagName)) {
            var html = popup.formatHtml(
              '<nobr>' +
                '<span onclick=$$._setIframeAlign(-2) class="edui-clickable">' +
                editor.getLang('default') +
                '</span>&nbsp;&nbsp;<span onclick=$$._setIframeAlign(-1) class="edui-clickable">' +
                editor.getLang('justifyleft') +
                '</span>&nbsp;&nbsp;<span onclick=$$._setIframeAlign(1) class="edui-clickable">' +
                editor.getLang('justifyright') +
                '</span>&nbsp;&nbsp;' +
                ' <span onclick="$$._updateIframe( this);" class="edui-clickable">' +
                editor.getLang('modify') +
                '</span></nobr>',
            )
            if (html) {
              popup.getDom('content').innerHTML = html
              popup.anchorEl = el
              popup.showAnchor(popup.anchorEl)
            } else {
              popup.hide()
            }
          }
        })
        editor.addListener('selectionchange', function (t, causeByUi) {
          if (!causeByUi) return
          var html = '',
            str = '',
            img = editor.selection.getRange().getClosedNode(),
            dialogs = editor.ui._dialogs
          if (img && img.tagName == 'IMG') {
            var dialogName = 'xy-resource'
            if (img.getAttribute('anchorname')) {
              dialogName = 'anchorDialog'
              html = popup.formatHtml(
                '<nobr>' +
                  '<span onclick=$$._onImgEditButtonClick("anchorDialog") class="edui-clickable">' +
                  editor.getLang('modify') +
                  '</span>&nbsp;&nbsp;' +
                  '<span onclick=$$._onRemoveButtonClick(\'anchor\') class="edui-clickable">' +
                  editor.getLang('delete') +
                  '</span></nobr>',
              )
            }
            if (domUtils.hasClass(img, 'loadingclass') || domUtils.hasClass(img, 'loaderrorclass')) {
              dialogName = ''
            }
            if (dialogName == '') {
              return
            }

            var actions = []
            actions.push('<nobr />')
            actions.push(
              '<span onclick=$$._onImgSetFloat("none") class="edui-clickable edui-popup-action-item">' +
                editor.getLang('default') +
                '</span>',
            )
            actions.push(
              '<span onclick=$$._onImgSetFloat("left") class="edui-clickable edui-popup-action-item">' +
                editor.getLang('justifyleft') +
                '</span>',
            )
            actions.push(
              '<span onclick=$$._onImgSetFloat("right") class="edui-clickable edui-popup-action-item">' +
                editor.getLang('justifyright') +
                '</span>',
            )
            actions.push(
              '<span onclick=$$._onImgSetFloat("center") class="edui-clickable edui-popup-action-item">' +
                editor.getLang('justifycenter') +
                '</span>',
            )
            if (img.getAttribute('data-formula-image') !== null) {
              actions.push(
                "<span onclick=\"$$._onImgEditButtonClick('formulaDialog');\" class='edui-clickable edui-popup-action-item'>" +
                  editor.getLang('formulaedit') +
                  '</span>',
              )
            }
            if (img.getAttribute('data-word-image')) {
              actions.push(
                "<span onclick=\"$$._onImgEditButtonClick('wordimageDialog');\" class='edui-clickable edui-popup-action-item'>" +
                  editor.getLang('save') +
                  '</span>',
              )
            } else {
              actions.push(
                '<span onclick="$$._onImgEditButtonClick(\'' +
                  dialogName +
                  '\');" class="edui-clickable edui-popup-action-item">' +
                  editor.getLang('modify') +
                  '</span>',
              )
            }
            actions.push('</nobr>')

            !html && (html = popup.formatHtml(actions.join('')))
          }
          if (editor.ui._dialogs.linkDialog) {
            var link = editor.queryCommandValue('link')
            var url
            if (link && (url = link.getAttribute('_href') || link.getAttribute('href', 2))) {
              var txt = url
              if (url.length > 30) {
                txt = url.substring(0, 20) + '...'
              }
              if (html) {
                html += '<div style="height:5px;"></div>'
              }
              html += popup.formatHtml(
                '<nobr>' +
                  editor.getLang('anchorMsg') +
                  ': <a target="_blank" href="' +
                  url +
                  '" title="' +
                  url +
                  '" >' +
                  txt +
                  '</a>' +
                  ' <span class="edui-clickable" onclick="$$._onEditButtonClick();">' +
                  editor.getLang('modify') +
                  '</span>' +
                  ' <span class="edui-clickable" onclick="$$._onRemoveButtonClick(\'unlink\');"> ' +
                  editor.getLang('clear') +
                  '</span></nobr>',
              )
              popup.showAnchor(link)
            }
          }

          if (html) {
            popup.getDom('content').innerHTML = html
            popup.anchorEl = img || link
            popup.showAnchor(popup.anchorEl)
          } else {
            popup.hide()
          }
        })
      },
      addXyContentButton(eidtorId) {
        const that = this
        window.UE.registerUI('xy-content', function (editor, uiName) {
          editor.registerCommand(uiName, {
            execCommand: function (cmdName, value) {
              that.handleXyContentButtonClick(cmdName, value)
            },
          })
          const _onMenuClick = function () {
            editor.execCommand(uiName, this.value)
          }
          const items = [
            {
              label: that.$t('CMS.UEditor.InsertCatalogLink'),
              value: 'catalog',
              theme: editor.options.theme,
              onclick: _onMenuClick,
            },
            {
              label: that.$t('CMS.UEditor.InsertContentLink'),
              value: 'content',
              theme: editor.options.theme,
              onclick: _onMenuClick,
            },
            {
              label: that.$t('CMS.UEditor.InsertImageGroup'),
              value: 'img_group',
              theme: editor.options.theme,
              onclick: _onMenuClick,
            },
          ]
          const ui = new UE.ui.MenuButton({
            editor: editor,
            className: 'edui-for-' + uiName,
            title: that.$t('CMS.UEditor.InsertContentLink'),
            items: items,
            onbuttonclick: function () {
              editor.execCommand(uiName, that.contentType)
            },
          })
          return ui
        })
      },
      // 拆分出来的栏目链接
      addXySplitCatalogButton(eidtorId) {
        const that = this
        window.UE.registerUI('xy-catalog', function (editor, uiName) {
          editor.registerCommand(uiName, {
            execCommand: function (cmdName, value) {
              that.openCatalogSelector = true
            },
          })
          const _onMenuClick = function () {
            editor.execCommand(uiName, this.value)
          }
          const items = {
            label: '栏目链接',
            value: 'catalog',
            theme: editor.options.theme,
            onclick: _onMenuClick,
          }
          const ui = new UE.ui.Button({
            editor: editor,
            className: 'edui-for-' + uiName,
            title: items.label,
            items: items,
            onclick: function () {
              editor.execCommand(uiName, that.contentType)
            },
          })
          return ui
        })
      },
      // 拆分出来的文章链接
      addXySplitContentButton(eidtorId) {
        const that = this
        window.UE.registerUI('xy-content-new', function (editor, uiName) {
          editor.registerCommand(uiName, {
            execCommand: function (cmdName, value) {
              that.openContentSelector = true
            },
          })
          const _onMenuClick = function () {
            editor.execCommand(uiName, this.value)
          }
          const items = {
            label: '文章链接',
            value: 'content',
            theme: editor.options.theme,
            onclick: _onMenuClick,
          }
          const ui = new UE.ui.Button({
            editor: editor,
            className: 'edui-for-' + uiName,
            title: items.label,
            items: items,
            onclick: function () {
              editor.execCommand(uiName, that.contentType)
            },
          })
          return ui
        })
      },
      handleXyContentButtonClick(cmd, value) {
        if (value == 'catalog') {
          this.openCatalogSelector = true
        } else {
          if (value == 'img_group') {
            this.contentType = 'image'
          }
          this.openContentSelector = true
        }
      },
      handleCatalogSelectorOk(catalogs) {
        if (catalogs && catalogs.length > 0) {
          var editor = window.UE.getEditor(this.editorId)
          editor.execCommand(
            'insertHTML',
            '<a href="' + catalogs[0].props.internalUrl + '">' + catalogs[0].name + '</a>',
          )
          this.openCatalogSelector = false
        } else {
          this.$modal.msgWarning(this.$t('Common.SelectFirst'))
        }
      },
      handleCatalogSelectorClose() {
        this.openCatalogSelector = false
      },
      handleContentSelectorOk(contents) {
        if (contents && contents.length > 0) {
          var editor = window.UE.getEditor(this.editorId)
          if (this.contentType == 'image') {
            // 插入组图
            const html =
              '<p class="text-align:center;"><img src="/UEditorPlus/themes/default/images/spacer.gif" ex_cid="' +
              contents[0].contentId +
              '" title="' +
              contents[0].title +
              '" class="img_group_placeholder" /></p>'
            editor.execCommand('insertHTML', html)
          } else {
            editor.execCommand('insertHTML', '<a href="' + contents[0].internalUrl + '">' + contents[0].title + '</a>')
          }
          this.openContentSelector = false
        } else {
          this.$modal.msgWarning(this.$t('Common.SelectFirst'))
        }
      },
      handleContentSelectorClose() {
        this.openContentSelector = false
        this.contentType = ''
      },
      addXyResourceButton(editorId) {
        const that = this
        window.UE.registerUI('xy-resource', function (editor, uiName) {
          editor.registerCommand(uiName, {
            execCommand: function (cmdName, value) {
              that.handleResourceButtonDialog(cmdName, value)
            },
          })
          const _onMenuClick = function () {
            editor.execCommand(uiName, this.value)
          }
          const items = [
            {
              label: that.$t('CMS.UEditor.ResourceType.Image'),
              value: 'image',
              theme: editor.options.theme,
              onclick: _onMenuClick,
            },
            {
              label: that.$t('CMS.UEditor.ResourceType.Audio'),
              value: 'audio',
              theme: editor.options.theme,
              onclick: _onMenuClick,
            },
            {
              label: that.$t('CMS.UEditor.ResourceType.Video'),
              value: 'video',
              theme: editor.options.theme,
              onclick: _onMenuClick,
            },
            {
              label: that.$t('CMS.UEditor.ResourceType.File'),
              value: 'file',
              theme: editor.options.theme,
              onclick: _onMenuClick,
            },
          ]
          const ui = new UE.ui.MenuButton({
            editor: editor,
            className: 'edui-for-' + uiName,
            title: that.$t('CMS.UEditor.InsertResource'),
            items: items,
            onbuttonclick: function () {
              editor.execCommand(uiName, that.resourceType)
            },
          })
          return ui
        })
      },
      // ---------------------------------------------------------------------------sky line
      // 拆分出来的插入单图
      addXySplitImageButton(eidtorId) {
        const that = this
        window.UE.registerUI('xy-image', function (editor, uiName) {
          editor.registerCommand(uiName, {
            execCommand: function (cmdName, value) {
              that.handleResourceButtonDialog(cmdName, value)
            },
          })
          const _onMenuClick = function () {
            editor.execCommand(uiName, this.value)
          }
          const items = {
            label: '插入图片',
            value: 'image',
            theme: editor.options.theme,
            onclick: _onMenuClick,
          }
          const ui = new UE.ui.Button({
            editor: editor,
            className: 'edui-for-' + uiName,
            title: items.label,
            items: items,
            onclick: function () {
              editor.execCommand(uiName, that.resourceType)
            },
          })
          return ui
        })
      },
      // 拆分出来的插入附件
      addXySplitFileButton(eidtorId) {
        const that = this
        window.UE.registerUI('xy-file', function (editor, uiName) {
          editor.registerCommand(uiName, {
            execCommand: function (cmdName, value) {
              that.handleResourceButtonDialog(cmdName, value)
            },
          })
          const _onMenuClick = function () {
            editor.execCommand(uiName, this.value)
          }
          const items = {
            label: '插入附件',
            value: 'file',
            theme: editor.options.theme,
            onclick: _onMenuClick,
          }
          const ui = new UE.ui.Button({
            editor: editor,
            className: 'edui-for-' + uiName,
            title: items.label,
            items: items,
            onclick: function () {
              editor.execCommand(uiName, that.resourceType)
            },
          })
          return ui
        })
      },
      // 拆分出来的插入视频
      addXySplitVideoButton(eidtorId) {
        const that = this
        window.UE.registerUI('xy-video', function (editor, uiName) {
          editor.registerCommand(uiName, {
            execCommand: function (cmdName, value) {
              that.handleResourceButtonDialog(cmdName, value)
            },
          })
          const _onMenuClick = function () {
            editor.execCommand(uiName, this.value)
          }
          const items = {
            label: '插入视频',
            value: 'video',
            theme: editor.options.theme,
            onclick: _onMenuClick,
          }
          const ui = new UE.ui.Button({
            editor: editor,
            className: 'edui-for-' + uiName,
            title: items.label,
            items: items,
            onclick: function () {
              editor.execCommand(uiName, that.resourceType)
            },
          })
          return ui
        })
      },
      // 拆分出来的插入音频
      addXySplitAudioButton(eidtorId) {
        const that = this
        window.UE.registerUI('xy-audio', function (editor, uiName) {
          editor.registerCommand(uiName, {
            execCommand: function (cmdName, value) {
              that.handleResourceButtonDialog(cmdName, value)
            },
          })
          const _onMenuClick = function () {
            editor.execCommand(uiName, this.value)
          }
          const items = {
            label: '插入音频',
            value: 'audio',
            theme: editor.options.theme,
            onclick: _onMenuClick,
          }
          const ui = new UE.ui.Button({
            editor: editor,
            className: 'edui-for-' + uiName,
            title: items.label,
            items: items,
            onclick: function () {
              editor.execCommand(uiName, that.resourceType)
            },
          })
          return ui
        })
      },
      // 资源库选择图片上传
      addResourceImages(eidtorId) {
        const that = this
        window.UE.registerUI('xy-resource-images', function (editor, uiName) {
          editor.registerCommand(uiName, {
            execCommand: function (cmdName, value) {
              that.handleResourceButtonDialog(cmdName, value)
            },
          })
          const _onMenuClick = function () {
            editor.execCommand(uiName, this.value)
          }
          const items = {
            label: '资源库图片上传',
            value: 'resource-images',
            theme: editor.options.theme,
            onclick: _onMenuClick,
          }
          const ui = new UE.ui.Button({
            editor: editor,
            className: 'edui-for-' + uiName,
            title: items.label,
            items: items,
            onclick: function () {
              editor.execCommand(uiName, that.resourceType)
            },
          })
          return ui
        })
      },
      // 资源库选择附件上传
      addResourceFiles(eidtorId) {
        const that = this
        window.UE.registerUI('xy-resource-files', function (editor, uiName) {
          editor.registerCommand(uiName, {
            execCommand: function (cmdName, value) {
              that.handleResourceButtonDialog(cmdName, value)
            },
          })
          const _onMenuClick = function () {
            editor.execCommand(uiName, this.value)
          }
          const items = {
            label: '资源库附件上传',
            value: 'resource-files',
            theme: editor.options.theme,
            onclick: _onMenuClick,
          }
          const ui = new UE.ui.Button({
            editor: editor,
            className: 'edui-for-' + uiName,
            title: items.label,
            items: items,
            onclick: function () {
              editor.execCommand(uiName, that.resourceType)
            },
          })
          return ui
        })
      },
      handleResourceButtonDialog(cmd, value) {
        if (cmd == 'xy-image') {
          getResourceClassId({
            resourceType: 'image',
          }).then(response => {
            this.openFileDialog = true
            this.uploadType = 'image'
            this.$nextTick(() => {
              this.$refs.uploadFile.resetResourceClassificationId(response.data.id)
            })
          })
        }
        if (cmd == 'xy-file') {
          getResourceClassId({
            resourceType: 'file',
          }).then(response => {
            this.openFileDialog = true
            this.uploadType = 'file'
            this.$nextTick(() => {
              this.$refs.uploadFile.resetResourceClassificationId(response.data.id)
            })
          })
        }
        if (cmd == 'xy-video') {
          this.openResourceDialog = true
          this.uploadType = 'video'
          this.sizeType = 3
        }

        if (cmd == 'xy-audio') {
          this.openResourceDialog = true
          this.uploadType = 'audio'
          this.sizeType = 0
        }

        if (cmd == 'xy-resource-images') {
          this.openResourceDialog = true
          this.uploadType = 'image'
          this.sizeType = 1
        }
        if (cmd == 'xy-resource-files') {
          this.openResourceDialog = true
          this.uploadType = 'file'
          this.sizeType = 0
        }
      },
      //上传成功
      uploadOk(results) {
        this.openFileDialog = false
        this.openResourceDialog = false
        var editor = window.UE.getEditor(this.editorId)
        if (results[0].resourceType == 'image') {
          results.forEach(r => {
            editor.execCommand('insertimage', {
              src: r.src,
              width: r.width,
              height: r.height,
            })
          })
        }
        // 附件上传，并且打开了附件预览
        if (results[0].resourceType == 'file') {
          let html = ''
          results.forEach(r => {
            if (r.suffix == 'pdf') {
              if (r.filePreviewButton) {
                html += `${pdfSvg}${r.name} <a href="${r.src}" target="_blank">预览</a> <a href="${r.downloadSrc}" target="_blank">下载</a> `
              } else {
                html += `${pdfSvg} <a href="${r.downloadSrc}" target="_blank">${r.name}</a>  `
              }
            } else if (r.suffix == 'txt') {
              html += `${txtSvg}<a href="${r.downloadSrc}" target="_blank">${r.name}</a> `
            } else if (r.suffix == 'ppt') {
              html += `${pptSvg}<a href="${r.downloadSrc}" target="_blank">${r.name}</a> `
            } else if (r.suffix == 'excel') {
              html += `${excelSvg}<a href="${r.downloadSrc}" target="_blank">${r.name}</a> `
            } else if (r.suffix == 'word') {
              html += `${wordSvg}<a href="${r.downloadSrc}" target="_blank">${r.name}</a> `
            } else if (r.suffix == 'xlsx') {
              html += `${xlsxSvg}<a href="${r.downloadSrc}" target="_blank">${r.name}</a> `
            } else if (r.suffix == 'html') {
              html += `${htmlSvg}<a href="${r.downloadSrc}" target="_blank">${r.name}</a> `
            } else {
              html += `<a href="${r.downloadSrc}" target="_blank">${r.name}</a> `
            }
          })
          editor.execCommand('insertHTML', html)
        }

        if (results[0].resourceType == 'audio') {
          let audio = ''
          results.forEach(r => {
            audio += `<p><audio src="${r.src}" controls ></audio></p><p></p>`
          })
          editor.execCommand('insertHTML', audio)
        }

        if (results[0].resourceType == 'video') {
          let video = ''
          results.forEach(r => {
            video += `<p><video src="${r.src}"  width='${r.width}' height='${r.height}' controls ></video></p><p></p>`
          })
          editor.execCommand('insertHTML', video)
        }
        if (results[0].resourceType == 'resource-images') {
          let images
          results.forEach(r => {
            images += `<img src = "${r.src}" width = '${r.width}' height = '${r.height}' style = 'margin-right:20px' ></img >`
          })
          // editor.execCommand('insertHTML', `<iframe src="./swiper.html">
          //     </iframe>`)
          editor.execCommand('insertHTML', images)
        }
      },

      // ---------------------------------------------------------------------------sky line
      // 插入第三方视频分享
      addThirdVideoButton(editorId) {
        const that = this
        window.UE.registerUI('xy-third-video', function (editor, uiName) {
          editor.registerCommand(uiName, {
            execCommand: function (cmdName) {
              that.handleThirdVideoButtonClick(cmdName)
            },
          })
          const ui = new UE.ui.Button({
            className: 'edui-for-' + uiName,
            name: that.$t('CMS.UEditor.InsertThirdVideo'),
            title: that.$t('CMS.UEditor.InsertThirdVideo'),
            onclick: function () {
              editor.execCommand(uiName)
            },
          })
          return ui
        })
      },
      handleThirdVideoButtonClick(cmd, value) {
        this.openThirdVideoDialog = true
      },
      handleThirdVideoDialogOk(result) {
        if (result && result.length > 0) {
          var editor = window.UE.getEditor(this.editorId)
          editor.execCommand('insertHTML', result)
        }
      },
      addXyWordCheckButton(eidtorId) {
        const that = this
        window.UE.registerUI('xy-check-word', function (editor, uiName) {
          editor.registerCommand(uiName, {
            execCommand: function (cmdName, value) {
              if (value == 'sensitive') {
                const txt = editor.getContentTxt()
                if (!txt || txt.length == 0) {
                  return
                }
                checkSensitiveWords(editor.getContentTxt()).then(response => {
                  if (response.data.length == 0) {
                    that.$modal.msgSuccess(that.$t('CMS.UEditor.NoSensitiveWord'))
                  } else {
                    that
                      .$prompt(response.data.join('<br/>'), that.$t('CMS.UEditor.FoundSensitiveWord'), {
                        confirmButtonText: that.$t('CMS.UEditor.ReplaceWord'),
                        cancelButtonText: that.$t('CMS.UEditor.HighlightWord'),
                        inputPlaceholder: that.$t('CMS.UEditor.InputReplacement'),
                        inputValue: '*',
                        dangerouslyUseHTMLString: true,
                        distinguishCancelAndClose: true,
                      })
                      .then(({ value }) => {
                        editor.execCommand('xy-replace-word2', response.data, value)
                      })
                      .catch(() => {
                        editor.execCommand('xy-highlight-word', response.data)
                      })
                  }
                })
              } else if (value == 'fallible') {
                checkFallibleWords(editor.getContentTxt()).then(response => {
                  if (response.data.length == 0) {
                    that.$modal.msgSuccess(that.$t('CMS.UEditor.NoFallibleWord'))
                  } else {
                    const str = response.data.map(item => item.w + ' > ' + item.r).join('<br/>')
                    that
                      .$confirm(str, that.$t('CMS.UEditor.FoundFallibleWord'), {
                        confirmButtonText: that.$t('CMS.UEditor.ReplaceWord'),
                        cancelButtonText: that.$t('CMS.UEditor.HighlightWord'),
                        dangerouslyUseHTMLString: true,
                        distinguishCancelAndClose: true,
                      })
                      .then(() => {
                        editor.execCommand('xy-replace-word', response.data)
                      })
                      .catch(() => {
                        editor.execCommand(
                          'xy-highlight-word',
                          response.data.map(item => item.w),
                        )
                      })
                  }
                })
              }
            },
          })
          editor.registerCommand('xy-highlight-word', {
            execCommand: function (cmdName, words) {
              let html = editor.getContent()
              // 先去掉可能存在的高亮标签
              html = html.replace(new RegExp('<span class="warning_tip">([^<]*)</span>', 'ig'), '$1')
              words.forEach(word => {
                html = html.replace(new RegExp(word, 'ig'), '<span class="warning_tip">' + word + '</span>')
              })
              editor.setContent(html)
            },
          })
          editor.registerCommand('xy-replace-word', {
            execCommand: function (cmdName, list) {
              let html = editor.getContent()
              // 先去掉可能存在的高亮标签
              html = html.replace(new RegExp('<span class="warning_tip">([^<]*)</span>', 'ig'), '$1')
              list.forEach(item => {
                html = html.replace(new RegExp(item.w, 'ig'), item.r)
              })
              editor.setContent(html)
            },
          })
          editor.registerCommand('xy-replace-word2', {
            execCommand: function (cmdName, words, replacement) {
              let html = editor.getContent()
              // 先去掉可能存在的高亮标签
              html = html.replace(new RegExp('<span class="warning_tip">([^<]*)</span>', 'ig'), '$1')
              words.forEach(word => {
                html = html.replace(new RegExp(word, 'ig'), replacement)
              })
              editor.setContent(html)
            },
          })
          const _onMenuClick = function () {
            editor.execCommand(uiName, this.value)
          }
          const items = [
            {
              label: that.$t('CMS.UEditor.SensitiveWordCheck'),
              value: 'sensitive',
              theme: editor.options.theme,
              onclick: _onMenuClick,
            },
            {
              label: that.$t('CMS.UEditor.FallibleWordCheck'),
              value: 'fallible',
              theme: editor.options.theme,
              onclick: _onMenuClick,
            },
          ]
          const ui = new UE.ui.MenuButton({
            editor: editor,
            className: 'edui-for-' + uiName,
            title: 'Check Word',
            items: items,
            onbuttonclick: function () {
              editor.execCommand(uiName, that.contentType)
            },
          })
          return ui
        })
      },
      // 插入地图
      addBaiduMapButton(editorId) {
        const that = this
        window.UE.registerUI('xy-baidu-map', function (editor, uiName) {
          editor.registerCommand(uiName, {
            execCommand: function (cmdName) {
              that.handleBaiduMapButtonClick(cmdName)
            },
          })
          const ui = new UE.ui.Button({
            className: 'edui-for-' + uiName,
            name: that.$t('CMS.UEditor.InsertBaiduMap'),
            title: that.$t('CMS.UEditor.InsertBaiduMap'),
            onclick: function () {
              editor.execCommand(uiName)
            },
          })
          return ui
        })
      },
      handleBaiduMapButtonClick(cmd, value) {
        this.openBaiduMapDialog = true
      },
      handleBaiduMapDialogOk(result) {
        if (result) {
          var editor = window.UE.getEditor(this.editorId)
          editor.execCommand(
            'inserthtml',
            '<img width="' + result.width + '" height="' + result.height + '" src="' + result.src + '"/>',
          )
        }
      },
    },
  }
</script>
<style>
  .edui-for-xy-resource .edui-menubutton-body .edui-icon {
    background-image: url('./images/image.png') !important;
    /* background-size: contain; */
  }

  .edui-for-xy-third-video .edui-button-body .edui-icon {
    background-image: url('./images/video.png') !important;
  }

  .edui-for-xy-content .edui-menubutton-body .edui-icon {
    background-image: url('./images/content.png') !important;
  }

  .edui-for-xy-check-word .edui-menubutton-body .edui-icon {
    background-image: url('./images/word.png') !important;
  }

  .edui-for-xy-baidu-map .edui-button-body .edui-icon {
    background-image: url('./images/map.png') !important;
  }

  .edui-for-xy-file .edui-button-body .edui-icon {
    background-image: url('./images/file.png') !important;
  }

  .edui-for-xy-image .edui-button-body .edui-icon {
    background-image: url('./images/image.png') !important;
  }

  .edui-for-xy-video .edui-button-body .edui-icon {
    background-image: url('./images/video.png') !important;
  }

  .edui-for-xy-audio .edui-button-body .edui-icon {
    background-image: url('./images/video.png') !important;
  }

  .edui-for-xy-content-new .edui-icon {
    background-image: url('./images/article.png') !important;
  }

  .edui-for-xy-catalog .edui-icon {
    background-image: url('./images/catalog.png') !important;
  }

  .edui-for-xy-resource-images .edui-button-body .edui-icon {
    background-image: url('./images/image.png') !important;
    border: 1px solid #ccc;
  }

  .edui-for-xy-resource-files .edui-button-body .edui-icon {
    background-image: url('./images/file.png') !important;
    border: 1px solid #ccc;
  }
</style>
